package kamil.dev.userservice.api;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import kamil.dev.common.http.user.UserCreateDTO;
import kamil.dev.common.http.user.UserDTO;
import kamil.dev.common.http.user.UserUpdateDTO;
import kamil.dev.common.http.user.UserWithContactInfoDTO;
import kamil.dev.userservice.domain.UserService;
import kamil.dev.userservice.api.UserDeleteDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * UserController
 */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService service;

    @PostMapping
    public UserWithContactInfoDTO createUser(@RequestBody @Valid UserCreateDTO request) {
        log.info("createUser", request);

        var user = this.service.createUser(request);

        return user;
    }

    @GetMapping("/{id}")
    public UserDTO findUser(@PathVariable(name = "id") Long userId) {
        log.info("findUser", userId);

        return this.service.findUserDtoById(userId);
    }

    @GetMapping("/{id}/details")
    public UserWithContactInfoDTO findUserDetails(@PathVariable(name = "id") Long userId) {
        log.info("findUserDetails", userId);

        var user = this.service.findUserById(userId);

        return user;
    }

    @GetMapping
    public List<UserDTO> findUsers(@RequestParam(name = "ids", required = false) List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            log.info("findUsersByIds", ids);

            return this.service.findUsersByIds(ids);
        }

        log.info("findUsers");

        return this.service.findUsers();
    }

    @PutMapping("/{id}")
    public UserWithContactInfoDTO updateUser(@RequestBody @Valid UserUpdateDTO request) {
        log.info("updateUser", request);

        var user = this.service.updateUser(request);

        return user;
    }

    @DeleteMapping("/{id}")
    public UserDeleteDTO deleteUser(@PathVariable(name = "id") Long userId) {
        log.info("deleteUser", userId);

        this.service.deleteUser(userId);

        return new UserDeleteDTO(userId);
    }
}
