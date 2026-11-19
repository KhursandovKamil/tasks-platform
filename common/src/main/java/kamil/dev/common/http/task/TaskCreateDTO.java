package kamil.dev.common.http.task;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * TaskCreateDTO
 */
public record TaskCreateDTO(
        @NotNull @NotEmpty String name,
        String description,
        @NotNull LocalDateTime startDate,
        @NotNull LocalDateTime endDate) {
}
