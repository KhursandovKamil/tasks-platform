package kamil.dev.common.http.task;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * TaskUpdateDTO
 */
public record TaskUpdateDTO(
        @NotNull Long id,
        @NotNull @NotEmpty String name) {
}
