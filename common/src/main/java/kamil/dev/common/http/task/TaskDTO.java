package kamil.dev.common.http.task;

import java.time.LocalDateTime;

/**
 * TaskDTO
 */
public record TaskDTO(
        Long id,
        String name,
        String description,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Boolean completed,
        LocalDateTime insertedOn,
        LocalDateTime updatedOn) {
}
