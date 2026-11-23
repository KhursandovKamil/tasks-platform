package kamil.dev.userservice.domain;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import kamil.dev.common.http.user.UserCreateDTO;
import kamil.dev.common.http.user.UserDTO;
import kamil.dev.common.http.user.UserUpdateDTO;
import kamil.dev.common.http.user.UserWithContactInfoDTO;
import kamil.dev.userservice.domain.db.UserContactInfoEntity;
import kamil.dev.userservice.domain.db.UserEntity;
import kamil.dev.userservice.domain.db.UserEntityMapper;
import kamil.dev.userservice.domain.db.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * UserService
 */
@Service
@Slf4j
@AllArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final UserEntityMapper mapper;

    @Transactional
    public UserWithContactInfoDTO createUser(UserCreateDTO request) {
        log.info("createUser", request);

        var user = this.mapper.toEntity(request);

        var now = LocalDateTime.now();

        var contactInfo = UserContactInfoEntity.builder()
                .email(request.email())
                .phone(request.phone())
                .address(request.address())
                .countryCode(request.countryCode())
                .city(request.city())
                .insertedOn(now)
                .updatedOn(now)
                .build();

        contactInfo.setUser(user);
        user.setContactInfo(contactInfo);

        user.setInsertedOn(now);
        user.setUpdatedOn(now);

        var savedEntity = this.repository.save(user);
        var userWithContactInfo = this.mapper.toWithContactInfoDTO(savedEntity);

        return userWithContactInfo;
    }

    public UserWithContactInfoDTO findUserById(Long userId) {
        var entity = this.findEntityById(userId);
        var user = this.mapper.toWithContactInfoDTO(entity);

        return user;
    }

    public UserDTO findUserDtoById(Long userId) {
        var entity = this.findEntityById(userId);
        var user = this.mapper.toDTO(entity);

        return user;
    }

    public List<UserDTO> findUsers() {
        log.info("findUsers");

        var entities = this.repository.findAll();
        var users = this.mapper.toDTOs(entities);

        return users;
    }

    public List<UserDTO> findUsersByIds(List<Long> userIds) {
        log.info("findUsersByIds", userIds);

        var entities = this.repository.findAllById(userIds);
        var users = this.mapper.toDTOs(entities);

        return users;
    }

    @Transactional
    public UserWithContactInfoDTO updateUser(UserUpdateDTO request) {
        log.info("updateUser", request);

        var entity = this.findEntityById(request.id());

        entity.setFirstName(request.firstName());
        entity.setLastName(request.lastName());
        entity.setImageUrl(request.imageUrl());

        var contactInfo = entity.getContactInfo();

        var now = LocalDateTime.now();

        if (contactInfo == null) {
            contactInfo = new UserContactInfoEntity();
            contactInfo.setUser(entity);
            entity.setContactInfo(contactInfo);
        }

        contactInfo.setEmail(request.email());
        contactInfo.setPhone(request.phone());
        contactInfo.setAddress(request.address());
        contactInfo.setCountryCode(request.countryCode());
        contactInfo.setCity(request.city());
        contactInfo.setUpdatedOn(now);

        entity.setUpdatedOn(now);

        var savedEntity = this.repository.save(entity);
        var user = this.mapper.toWithContactInfoDTO(savedEntity);

        return user;
    }

    @Transactional
    public void deleteUser(Long userId) {
        log.info("deleteUser", userId);

        var entity = this.findEntityById(userId);

        // when deleting an account, also remove all users that belong to that account
        if (entity.getParentId() == null) {
            var contactInfoIds = this.repository.findContactInfoIdsByParentId(userId);
            this.repository.deleteChildrenByParentId(userId);
            if (!contactInfoIds.isEmpty()) {
                this.repository.deleteContactInfosByIds(contactInfoIds);
            }
        }

        this.repository.delete(entity);
    }

    private UserEntity findEntityById(Long userId) {
        var user = this.repository.loadUserWithContactInfo(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        return user;
    }
}
