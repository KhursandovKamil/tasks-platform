package kamil.dev.userservice.domain.db;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * UserRepository
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    @Query("select u from UserEntity u left join fetch u.contactInfo where u.id = :id")
    Optional<UserEntity> loadUserWithContactInfo(Long id);

    List<UserEntity> findByParentId(Long parentId);

}
