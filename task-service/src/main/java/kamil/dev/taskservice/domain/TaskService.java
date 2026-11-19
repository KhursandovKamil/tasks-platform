package kamil.dev.taskservice.domain;

import java.util.List;

import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import kamil.dev.common.http.task.TaskCreateDTO;
import kamil.dev.common.http.task.TaskUpdateDTO;
import kamil.dev.common.http.task.TaskDTO;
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

    public TaskDTO createTask(TaskCreateDTO request) {
        log.info("createTask", request);

        var entity = this.mapper.toEntity(request);

        entity.setIsCompleted(false);

        var savedEntity = this.repository.save(entity);
        var task = this.mapper.toDTO(savedEntity);

        return task;
    }

    public TaskDTO findTaskById(Long taskId) {
        var entity = this.findEntityById(taskId);
        var task = this.mapper.toDTO(entity);

        return task;
    }

    public List<TaskDTO> findTasks() {
        log.info("findTasks");

        var entities = this.repository.findAll();
        var tasks = this.mapper.toDTOs(entities);

        return tasks;
    }

    public TaskDTO updateTask(TaskUpdateDTO request) {
        log.info("updateTask", request);

        var entity = this.findEntityById(request.id());

        entity.setName(request.name());

        this.repository.save(entity);

        var task = this.mapper.toDTO(entity);

        return task;
    }

    public void deleteTask(Long taskId) {
        log.info("deleteTask", taskId);

        this.findEntityById(taskId);

        this.repository.deleteById(taskId);
    }

    public void setAsCompleted(Long taskId) {
        log.info("setAsCompleted", taskId);

        var entity = this.findEntityById(taskId);

        if (entity.getIsCompleted()) {
            log.info("setAsCompleted -> already completed", taskId);
            return;
        }

        entity.setIsCompleted(true);

        this.repository.save(entity);
    }

    private TaskEntity findEntityById(Long taskId) {
        var task = this.repository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task not found: " + taskId));

        return task;
    }
}
