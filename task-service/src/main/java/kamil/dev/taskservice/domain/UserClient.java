package kamil.dev.taskservice.domain;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import kamil.dev.common.http.user.UserDTO;
import lombok.extern.slf4j.Slf4j;

/**
 * UserClient - contacts auth-service (user service) via REST API
 * to resolve task assignees.
 */
@Slf4j
@Service
public class UserClient {

    private final RestClient restClient;

    public UserClient(@Value("${userservice.url}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    /**
     * Finds a user by id via GET /users/{id}. Returns empty when the user
     * service reports that the user does not exist.
     */
    public Optional<UserDTO> findUserById(Long userId) {
        try {
            var user = this.restClient.get()
                    .uri("/users/{id}", userId)
                    .retrieve()
                    .body(UserDTO.class);

            if (user == null) {
                log.info("User not found by user-service: {}", userId);
                return Optional.empty();
            }

            return Optional.of(user);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw e;
        }
    }
}
