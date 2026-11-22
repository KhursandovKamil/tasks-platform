package kamil.dev.userservice.domain;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityNotFoundException;
import kamil.dev.userservice.domain.db.UserEntity;
import kamil.dev.userservice.domain.db.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for UserService.deleteUser - covers account deletion cascading
 * to the users that belong to that account.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserService service;

    @Test
    void deleteUser_deletesMemberUserOnly() {
        var member = new UserEntity();
        member.setId(2L);
        member.setParentId(1L);

        when(repository.loadUserWithContactInfo(2L)).thenReturn(Optional.of(member));

        service.deleteUser(2L);

        verify(repository).delete(member);
    }

    @Test
    void deleteUser_deletesAccountAndItsMembers() {
        var account = new UserEntity();
        account.setId(1L);
        account.setParentId(null);

        var member1 = new UserEntity();
        member1.setId(2L);
        member1.setParentId(1L);
        var member2 = new UserEntity();
        member2.setId(3L);
        member2.setParentId(1L);

        when(repository.loadUserWithContactInfo(1L)).thenReturn(Optional.of(account));
        when(repository.findContactInfoIdsByParentId(1L)).thenReturn(List.of(10L, 20L));

        service.deleteUser(1L);

        verify(repository).deleteChildrenByParentId(1L);
        verify(repository).deleteContactInfosByIds(List.of(10L, 20L));
        verify(repository).delete(account);
    }

    @Test
    void deleteUser_accountWithoutMembers_deletesOnlyAccount() {
        var account = new UserEntity();
        account.setId(1L);
        account.setParentId(null);

        when(repository.loadUserWithContactInfo(1L)).thenReturn(Optional.of(account));
        when(repository.findByParentId(1L)).thenReturn(List.of());

        service.deleteUser(1L);

        verify(repository).delete(account);
    }

    @Test
    void deleteUser_unknownUser_throwsEntityNotFoundException() {
        when(repository.loadUserWithContactInfo(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteUser(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("User not found: 99");
    }
}
