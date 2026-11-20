package kamil.dev.common.api;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import kamil.dev.common.http.user.UserDTO;
import lombok.extern.slf4j.Slf4j;

/**
 * UserClient - contacts user-service via REST API
 * to resolve task assignees.
 */
@Slf4j
@Service
public class UserClient {

    private final RestClient restClient;
    private final String baseUrl;

    public UserClient(@Value("${userservice.url}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
        this.baseUrl = baseUrl;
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

    /**
     * Finds multiple users by ids via GET /users?ids=... . Returns a map keyed
     * by user id, empty when none are found.
     */
    public Map<Long, UserDTO> findUsersByIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }

        try {
            var builder = UriComponentsBuilder.fromUriString(baseUrl).path("/users");
            for (Long id : userIds) {
                builder.queryParam("ids", id);
            }

            var users = this.restClient.get()
                    .uri(builder.build().toUri())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<UserDTO>>() {
                    });

            if (users == null || users.isEmpty()) {
                return Map.of();
            }

            return users.stream()
                    .collect(Collectors.toMap(UserDTO::id, user -> user));
        } catch (RestClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.warn("User service returned 404 for ids {}", userIds);
                return Map.of();
            }
            throw e;
        }
    }
}
