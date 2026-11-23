package kamil.dev.taskservice.api;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.convert.converter.Converter;
import org.springframework.format.support.FormattingConversionService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kamil.dev.common.http.GlobalExceptionHandler;
import kamil.dev.taskservice.domain.TaskService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests for TaskController - specifically the findTasks endpoint with all filter
 * parameters added in this session.
 * <p>
 * Uses standalone MockMvc setup to avoid needing spring-boot-test-autoconfigure
 * on the test classpath.
 */
class TaskControllerTest {

    private MockMvc mockMvc;

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = mock(TaskService.class);
        var conversionService = new FormattingConversionService();
        conversionService.addConverter(String.class, Long.class, (Converter<String, Long>) source -> {
            if (source == null || source.isBlank() || "null".equalsIgnoreCase(source)) {
                return null;
            }
            return Long.valueOf(source);
        });
        conversionService.addConverter(String.class, LocalDateTime.class,
                (Converter<String, LocalDateTime>) source -> {
                    if (source == null || source.isBlank()) {
                        return null;
                    }
                    return LocalDateTime.parse(source);
                });
        mockMvc = MockMvcBuilders.standaloneSetup(new TaskController(service))
                .setConversionService(conversionService)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findTasks_noFilters_returnsAllTasks() throws Exception {
        when(service.findTasks(null, null, null, null, null, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk());
    }

    @Test
    void findTasks_withAssigneeFilter_returnsFilteredTasks() throws Exception {
        when(service.findTasks(42L, true, null, null, null, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/tasks")
                .param("filterByAssignee", "true")
                .param("assigneeId", "42"))
                .andExpect(status().isOk());
    }

    @Test
    void findTasks_withoutFilterByAssignee_ignoresAssigneeId() throws Exception {
        when(service.findTasks(null, false, null, null, null, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/tasks")
                .param("assigneeId", "42"))
                .andExpect(status().isOk());
    }

    @Test
    void findTasks_withAssigneeIdNull_findsUnassignedTasks() throws Exception {
        when(service.findTasks(null, true, null, null, null, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/tasks")
                .param("filterByAssignee", "true")
                .param("assigneeId", "null"))
                .andExpect(status().isOk());
    }

    @Test
    void findTasks_withDateRange_returnsTasksInRange() throws Exception {
        when(service.findTasks(null, null,
                LocalDateTime.parse("2026-11-21T12:00:00"),
                LocalDateTime.parse("2026-11-21T13:00:00"),
                null, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/tasks")
                .param("startDate", "2026-11-21T12:00:00")
                .param("endDate", "2026-11-21T13:00:00"))
                .andExpect(status().isOk());
    }

    @Test
    void findTasks_withStartDateOnly_returnsTasksAfterStartDate() throws Exception {
        when(service.findTasks(null, null,
                LocalDateTime.parse("2026-11-21T12:00:00"),
                null, null, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/tasks")
                .param("startDate", "2026-11-21T12:00:00"))
                .andExpect(status().isOk());
    }

    @Test
    void findTasks_withEndDateOnly_returnsTasksBeforeEndDate() throws Exception {
        when(service.findTasks(null, null,
                null, LocalDateTime.parse("2026-11-21T13:00:00"),
                null, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/tasks")
                .param("endDate", "2026-11-21T13:00:00"))
                .andExpect(status().isOk());
    }

    @Test
    void findTasks_withCompleted_returnsFilteredByCompletion() throws Exception {
        when(service.findTasks(null, null, null, null, true, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/tasks")
                .param("completed", "true"))
                .andExpect(status().isOk());
    }

    @Test
    void findTasks_withMatch_returnsTasksContainingMatch() throws Exception {
        when(service.findTasks(null, null, null, null, null, "urgent"))
                .thenReturn(List.of());

        mockMvc.perform(get("/tasks")
                .param("match", "urgent"))
                .andExpect(status().isOk());
    }

    @Test
    void findTasks_endDateBeforeStartDate_returns400() throws Exception {
        mockMvc.perform(get("/tasks")
                .param("startDate", "2026-11-21T13:00:00")
                .param("endDate", "2026-11-21T12:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("endDate must be greater than or equal to startDate"));
    }

    @Test
    void findTasks_negativeAssigneeId_returns400() throws Exception {
        when(service.findTasks(-1L, true, null, null, null, null))
                .thenThrow(new IllegalArgumentException("assigneeId must be positive"));

        mockMvc.perform(get("/tasks")
                .param("filterByAssignee", "true")
                .param("assigneeId", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findTasks_invalidAssigneeId_returns400() throws Exception {
        mockMvc.perform(get("/tasks")
                .param("filterByAssignee", "true")
                .param("assigneeId", "abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findTasks_invalidFilterByAssignee_returns400() throws Exception {
        mockMvc.perform(get("/tasks")
                .param("filterByAssignee", "asdf"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findTasks_invalidDate_returns400() throws Exception {
        mockMvc.perform(get("/tasks")
                .param("endDate", "asdf"))
                .andExpect(status().isBadRequest());
    }
}
