package kamil.dev.common.http.user;

import java.time.LocalDateTime;

/**
 * UserDTO (1st table only - UserEntity)
 */
public record UserDTO(
        Long id,
        String firstName,
        String lastName,
        String imageUrl,
        LocalDateTime insertedOn,
        LocalDateTime updatedOn) {
}
