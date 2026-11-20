package kamil.dev.common.http.task;

import java.time.LocalDateTime;

import kamil.dev.common.http.user.UserDTO;
import lombok.Builder;

/**
 * TaskDTO
 */
@Builder
public record TaskDTO(
        Long id,
        String name,
        String description,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Boolean completed,
        LocalDateTime insertedOn,
        LocalDateTime updatedOn,
        UserDTO assignee) {
}
