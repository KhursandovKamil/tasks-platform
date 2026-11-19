package kamil.dev.common.http.task;

import java.time.LocalDateTime;

/**
 * TaskDTO
 */
public record TaskDTO(
        Long id,
        String name,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Boolean isCompleted) {
}
