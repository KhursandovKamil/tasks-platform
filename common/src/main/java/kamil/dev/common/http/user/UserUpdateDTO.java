package kamil.dev.common.http.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * UserUpdateDTO
 */
public record UserUpdateDTO(
        @NotNull Long id,
        String firstName,
        String lastName,
        @NotNull @NotEmpty @Email String email,
        String imageUrl,
        String phone,
        String address,
        String countryCode,
        String city) {
}
