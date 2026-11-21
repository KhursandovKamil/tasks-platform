package kamil.dev.common.http.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * UserCreateDTO
 */
public record UserCreateDTO(
        @NotNull @NotEmpty String firstName,
        @NotNull @NotEmpty String lastName,
        @NotNull @NotEmpty @Email String email,
        String imageUrl,
        String phone,
        String address,
        String countryCode,
        String city,
        Long parentId) {
}
