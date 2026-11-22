package kamil.dev.common.http.user;

import java.time.LocalDateTime;

/**
 * UserWithContactInfoDTO (UserEntity joined with UserContactInfoEntity)
 */
public record UserWithContactInfoDTO(
        Long id,
        String firstName,
        String lastName,
        String imageUrl,
        String email,
        String phone,
        String address,
        String countryCode,
        String city,
        boolean isAccount,
        Long parentId,
        LocalDateTime insertedOn,
        LocalDateTime updatedOn) {
}
