package kamil.dev.common.http.user;

import java.time.LocalDateTime;

import lombok.Builder;

/**
 * UserDTO (1st table only - UserEntity)
 */
@Builder
public record UserDTO(
        Long id,
        String firstName,
        String lastName,
        String imageUrl,
        boolean isAccount,
        Long parentId,
        LocalDateTime insertedOn,
        LocalDateTime updatedOn) {
}
