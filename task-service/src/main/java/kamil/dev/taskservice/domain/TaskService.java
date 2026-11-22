package kamil.dev.taskservice.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import kamil.dev.common.api.UserClient;
import kamil.dev.common.http.task.TaskCreateDTO;
import kamil.dev.common.http.task.TaskUpdateDTO;
import kamil.dev.common.http.task.TaskDTO;
import kamil.dev.common.http.user.UserDTO;
import kamil.dev.taskservice.domain.db.TaskEntity;
import kamil.dev.taskservice.domain.db.TaskEntityMapper;
import kamil.dev.taskservice.domain.db.TaskRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * TasksService
 */
@Service
@Slf4j
@AllArgsConstructor
public class TaskService {
    private final TaskRepository repository;
    private final TaskEntityMapper mapper;
    private final UserClient userClient;

    @Transactional
    public TaskDTO createTask(TaskCreateDTO request) {
        log.info("createTask", request);

        var entity = this.mapper.toEntity(request);

        entity.setCompleted(false);

        var now = LocalDateTime.now();

        entity.setInsertedOn(now);
        entity.setUpdatedOn(now);

        var savedEntity = this.repository.save(entity);
        var task = this.mapper.toDTO(savedEntity);

        return task;
    }

    public TaskDTO findTaskById(Long taskId) {
        var entity = this.findEntityById(taskId);
        var task = this.mapper.toDTO(entity);

        return this.attachAssignee(entity, task);
    }

    @Transactional
    public TaskDTO assignUser(Long taskId, Long userId) {
        log.info("assignUser", taskId, userId);

        var entity = this.findEntityById(taskId);

        var assignee = this.userClient.findUserById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        entity.setAssigneeId(assignee.id());
        entity.setUpdatedOn(LocalDateTime.now());

        var savedEntity = this.repository.save(entity);

        var task = this.mapper.toDTO(savedEntity);

        return this.attachAssignee(savedEntity, task);
    }

    public List<TaskDTO> findTasks(
            Long assigneeId,
            Boolean filterByAssignee,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Boolean completed,
            String match) {
        log.info("findTasks", assigneeId, filterByAssignee, startDate, endDate, completed, match);

        // assigneeId is only considered when filterByAssignee is explicitly true;
        // absent/false filterByAssignee means ignore assigneeId entirely.
        boolean applyAssigneeFilter = Boolean.TRUE.equals(filterByAssignee);

        // blank match means "no filter"
        if (match != null && match.isBlank()) {
            match = null;
        }

        var entities = this.repository.findTasks(
                assigneeId, applyAssigneeFilter, startDate, endDate, completed, match);

        var tasks = this.mapper.toDTOs(entities);

        var userIds = entities.stream()
                .map(TaskEntity::getAssigneeId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        var usersById = this.userClient.findUsersByIds(userIds);

        return IntStream.range(0, tasks.size())
                .mapToObj(i -> this.attachAssignee(entities.get(i), tasks.get(i), usersById))
                .toList();
    }

    @Transactional
    public TaskDTO updateTask(TaskUpdateDTO request) {
        log.info("updateTask", request);

        var entity = this.findEntityById(request.id());

        entity.setName(request.name());
        entity.setDescription(request.description());

        if (request.assigneeId() != null) {
            this.userClient.findUserById(request.assigneeId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.assigneeId()));
            entity.setAssigneeId(request.assigneeId());
        }

        entity.setUpdatedOn(LocalDateTime.now());

        var savedEntity = this.repository.save(entity);

        var task = this.mapper.toDTO(savedEntity);

        return this.attachAssignee(savedEntity, task);
    }

    @Transactional
    public void deleteTask(Long taskId) {
        log.info("deleteTask", taskId);

        this.findEntityById(taskId);

        this.repository.deleteById(taskId);
    }

    @Transactional
    public TaskDTO setAsCompleted(Long taskId) {
        log.info("setAsCompleted", taskId);

        var entity = this.findEntityById(taskId);

        if (entity.getCompleted()) {
            log.info("setAsCompleted -> already completed", taskId);

            var task = this.mapper.toDTO(entity);

            return task;
        }

        entity.setCompleted(true);
        entity.setUpdatedOn(LocalDateTime.now());

        var savedEntity = this.repository.save(entity);
        var task = this.mapper.toDTO(savedEntity);

        return task;
    }

    /**
     * Attaches the assignee user (fetched from the user service) to the task DTO.
     * When the task has no assignee, or the assignee cannot be resolved, the
     * assignee is left empty.
     */
    private TaskDTO attachAssignee(TaskEntity entity, TaskDTO task) {
        if (entity.getAssigneeId() == null) {
            return task;
        }

        var assignee = this.userClient.findUserById(entity.getAssigneeId()).orElse(null);

        return TaskDTO.builder()
                .id(task.id())
                .name(task.name())
                .description(task.description())
                .startDate(task.startDate())
                .endDate(task.endDate())
                .completed(task.completed())
                .insertedOn(task.insertedOn())
                .updatedOn(task.updatedOn())
                .assignee(assignee)
                .build();
    }

    /**
     * Attaches the assignee user to the task DTO using a pre-fetched map of
     * users keyed by id (used for batch loading in findTasks).
     */
    private TaskDTO attachAssignee(TaskEntity entity, TaskDTO task, Map<Long, UserDTO> usersById) {
        if (entity.getAssigneeId() == null) {
            return task;
        }

        var assignee = usersById.get(entity.getAssigneeId());

        return TaskDTO.builder()
                .id(task.id())
                .name(task.name())
                .description(task.description())
                .startDate(task.startDate())
                .endDate(task.endDate())
                .completed(task.completed())
                .insertedOn(task.insertedOn())
                .updatedOn(task.updatedOn())
                .assignee(assignee)
                .build();
    }

    private TaskEntity findEntityById(Long taskId) {
        var task = this.repository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task not found: " + taskId));

        return task;
    }
}
