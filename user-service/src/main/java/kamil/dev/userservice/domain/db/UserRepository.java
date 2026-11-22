package kamil.dev.userservice.domain.db;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * UserRepository
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    @Query("select u from UserEntity u left join fetch u.contactInfo where u.id = :id")
    Optional<UserEntity> loadUserWithContactInfo(Long id);

    List<UserEntity> findByParentId(Long parentId);

    @Query("select u.contactInfo.id from UserEntity u where u.parentId = :parentId and u.contactInfo is not null")
    List<Long> findContactInfoIdsByParentId(Long parentId);

    @Modifying
    @Query("delete from UserEntity u where u.parentId = :parentId")
    void deleteChildrenByParentId(Long parentId);

    @Modifying
    @Query("delete from UserContactInfoEntity c where c.id in :ids")
    void deleteContactInfosByIds(@Param("ids") List<Long> ids);

}
