package kamil.dev.taskservice.api;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kamil.dev.common.http.task.TaskCreateDTO;
import kamil.dev.common.http.task.TaskDTO;
import kamil.dev.common.http.task.TaskUpdateDTO;
import kamil.dev.taskservice.domain.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * TasksController
 */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService service;

    @PostMapping
    public TaskDTO createTask(@RequestBody @Valid TaskCreateDTO request) {
        log.info("createTask", request);

        var task = this.service.createTask(request);

        return task;
    }

    @GetMapping("/{id}")
    public TaskDTO findTask(@PathVariable(name = "id") Long taskId) {
        log.info("findTask", taskId);

        var task = this.service.findTaskById(taskId);

        return task;
    }

    @GetMapping
    public List<TaskDTO> findTasks(
            @RequestParam(name = "assigneeId", required = false) @Positive Long assigneeId,
            @RequestParam(name = "filterByAssignee", required = false) Boolean filterByAssignee,
            @RequestParam(name = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(name = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(name = "completed", required = false) Boolean completed,
            @RequestParam(name = "match", required = false) String match) {
        log.info("findTasks", assigneeId, filterByAssignee, startDate, endDate, completed, match);

        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate must be greater than or equal to startDate");
        }

        var tasks = this.service.findTasks(assigneeId, filterByAssignee, startDate, endDate, completed, match);

        return tasks;
    }

    @PutMapping("/{id}")
    public TaskDTO updateTask(@RequestBody @Valid TaskUpdateDTO request) {
        log.info("updateTask", request);

        var task = this.service.updateTask(request);

        return task;
    }

    @DeleteMapping("/{id}")
    public TaskDeleteDTO deleteTask(@PathVariable(name = "id") Long taskId) {
        log.info("deleteTask", taskId);

        this.service.deleteTask(taskId);

        return new TaskDeleteDTO(taskId);
    }

    @PostMapping("/{taskId}/assign-user/{userId}")
    public TaskDTO assignUser(
            @PathVariable(name = "taskId") Long taskId,
            @PathVariable(name = "userId") Long userId) {
        log.info("assignUser", taskId, userId);

        var task = this.service.assignUser(taskId, userId);

        return task;
    }

    @PostMapping("/{id}/complete")
    public TaskDTO setAsCompleted(
            @PathVariable(name = "id") Long taskId) {
        log.info("setAsCompleted", taskId);

        var task = this.service.setAsCompleted(taskId);

        return task;
    }
}
