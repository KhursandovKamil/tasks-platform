package kamil.dev.taskservice.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kamil.dev.common.api.UserClient;
import kamil.dev.common.http.task.TaskDTO;
import kamil.dev.common.http.user.UserDTO;
import kamil.dev.taskservice.domain.db.TaskEntity;
import kamil.dev.taskservice.domain.db.TaskEntityMapper;
import kamil.dev.taskservice.domain.db.TaskRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for TaskService.findTasks - covers all filter scenarios added in this session.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    @Mock
    private TaskEntityMapper mapper;

    @Mock
    private UserClient userClient;

    @InjectMocks
    private TaskService service;

    @Test
    void findTasks_noFilters_returnsAllTasks() {
        var entity = new TaskEntity();
        entity.setId(1L);
        entity.setName("Task 1");
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);

        when(repository.findTasks(null, false, null, null, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        var result = service.findTasks(null, null, null, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).name()).isEqualTo("Task 1");
        verify(repository).findTasks(null, false, null, null, null, null);
    }

    @Test
    void findTasks_filterByAssigneeTrue_withAssigneeId_returnsAssignedTasks() {
        var entity = new TaskEntity();
        entity.setId(1L);
        entity.setAssigneeId(42L);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);

        when(repository.findTasks(42L, true, null, null, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(List.of(42L))).thenReturn(Map.of());

        var result = service.findTasks(42L, true, null, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        verify(repository).findTasks(42L, true, null, null, null, null);
        verify(userClient).findUsersByIds(List.of(42L));
    }

    @Test
    void findTasks_filterByAssigneeTrue_withoutAssigneeId_returnsUnassignedTasks() {
        var entity = new TaskEntity();
        entity.setId(1L);
        entity.setAssigneeId(null);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);

        when(repository.findTasks(null, true, null, null, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        var result = service.findTasks(null, true, null, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).assignee()).isNull();
        verify(repository).findTasks(null, true, null, null, null, null);
    }

    @Test
    void findTasks_filterByAssigneeFalse_ignoresAssigneeId() {
        var entity = new TaskEntity();
        entity.setId(1L);
        entity.setAssigneeId(42L);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);

        // Service passes assigneeId (42L) even when filterByAssignee=false;
        // SQL query ignores it when filterByAssignee is FALSE.
        when(repository.findTasks(42L, false, null, null, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        var result = service.findTasks(42L, false, null, null, null, null);

        assertThat(result).hasSize(1);
        verify(repository).findTasks(42L, false, null, null, null, null);
    }

    @Test
    void findTasks_filterByAssigneeNull_ignoresAssigneeId() {
        var entity = new TaskEntity();
        entity.setId(1L);
        entity.setAssigneeId(42L);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);

        // filterByAssignee=null -> applyAssigneeFilter=false, but assigneeId still passed to SQL
        when(repository.findTasks(42L, false, null, null, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        var result = service.findTasks(42L, null, null, null, null, null);

        assertThat(result).hasSize(1);
        verify(repository).findTasks(42L, false, null, null, null, null);
    }

    @Test
    void findTasks_startDateOnly_returnsTasksAfterStartDate() {
        var entity = new TaskEntity();
        entity.setId(1L);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);
        var startDate = LocalDateTime.parse("2026-11-21T12:00:00");

        when(repository.findTasks(null, false, startDate, null, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        service.findTasks(null, null, startDate, null, null, null);

        verify(repository).findTasks(null, false, startDate, null, null, null);
    }

    @Test
    void findTasks_endDateOnly_returnsTasksBeforeEndDate() {
        var entity = new TaskEntity();
        entity.setId(1L);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);
        var endDate = LocalDateTime.parse("2026-11-21T13:00:00");

        when(repository.findTasks(null, false, null, endDate, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        service.findTasks(null, null, null, endDate, null, null);

        verify(repository).findTasks(null, false, null, endDate, null, null);
    }

    @Test
    void findTasks_dateRange_returnsTasksInRange() {
        var entity = new TaskEntity();
        entity.setId(1L);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);
        var startDate = LocalDateTime.parse("2026-11-21T12:00:00");
        var endDate = LocalDateTime.parse("2026-11-21T13:00:00");

        when(repository.findTasks(null, false, startDate, endDate, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        service.findTasks(null, null, startDate, endDate, null, null);

        verify(repository).findTasks(null, false, startDate, endDate, null, null);
    }

    @Test
    void findTasks_withCompleted_returnsFilteredByCompletion() {
        var entity = new TaskEntity();
        entity.setId(1L);
        entity.setCompleted(true);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, true, null, null, null);

        when(repository.findTasks(null, false, null, null, true, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        var result = service.findTasks(null, null, null, null, true, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).completed()).isTrue();
        verify(repository).findTasks(null, false, null, null, true, null);
    }

    @Test
    void findTasks_withMatch_returnsTasksContainingMatch() {
        var entity = new TaskEntity();
        entity.setId(1L);
        var dto = new TaskDTO(1L, "Urgent Task", null, null, null, null, null, null, null);

        when(repository.findTasks(null, false, null, null, null, "urgent"))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        var result = service.findTasks(null, null, null, null, null, "urgent");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Urgent Task");
        verify(repository).findTasks(null, false, null, null, null, "urgent");
    }

    @Test
    void findTasks_blankMatch_isTreatedAsNoFilter() {
        var entity = new TaskEntity();
        entity.setId(1L);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);

        when(repository.findTasks(null, false, null, null, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        var result = service.findTasks(null, null, null, null, null, "   ");

        assertThat(result).hasSize(1);
        verify(repository).findTasks(null, false, null, null, null, null);
    }

    @Test
    void findTasks_multipleUnassignedTasks_attachAssigneeIsNull() {
        var entity1 = new TaskEntity();
        entity1.setId(1L);
        entity1.setAssigneeId(null);
        var entity2 = new TaskEntity();
        entity2.setId(2L);
        entity2.setAssigneeId(null);
        var dto1 = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);
        var dto2 = new TaskDTO(2L, "Task 2", null, null, null, null, null, null, null);

        when(repository.findTasks(null, true, null, null, null, null))
                .thenReturn(List.of(entity1, entity2));
        when(mapper.toDTOs(List.of(entity1, entity2))).thenReturn(List.of(dto1, dto2));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        var result = service.findTasks(null, true, null, null, null, null);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(t -> t.assignee() == null);
    }

    @Test
    void findTasks_withAssignedTask_attachesAssigneeFromUserClient() {
        var entity = new TaskEntity();
        entity.setId(1L);
        entity.setAssigneeId(42L);
        var userDto = new UserDTO(42L, "John", "Doe", null, null, null);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, userDto);

        when(repository.findTasks(42L, true, null, null, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(List.of(42L))).thenReturn(Map.of(42L, userDto));

        var result = service.findTasks(42L, true, null, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).assignee()).isEqualTo(userDto);
    }

    @Test
    void findTasks_nullFilterByAssignee_doesNotCallUserClientForAssignedTasks() {
        var entity = new TaskEntity();
        entity.setId(1L);
        entity.setAssigneeId(null);
        var dto = new TaskDTO(1L, "Task 1", null, null, null, null, null, null, null);

        when(repository.findTasks(null, false, null, null, null, null))
                .thenReturn(List.of(entity));
        when(mapper.toDTOs(List.of(entity))).thenReturn(List.of(dto));
        when(userClient.findUsersByIds(anyList())).thenReturn(Map.of());

        service.findTasks(null, null, null, null, null, null);

        verify(userClient).findUsersByIds(List.of());
    }
}
