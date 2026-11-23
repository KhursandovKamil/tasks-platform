package kamil.dev.userservice.domain.db;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import kamil.dev.common.db.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;

/**
 * UserEntity
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "users")
public class UserEntity extends BaseEntity {

    @Column(name = "first_name", nullable = false, updatable = true)
    private String firstName;

    @Column(name = "last_name", nullable = false, updatable = true)
    private String lastName;

    @Column(name = "image_url", nullable = true, updatable = true, length = 300)
    private String imageUrl;

    @Column(name = "parent_id", nullable = true, updatable = true)
    private Long parentId;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "contact_info_id", nullable = true)
    private UserContactInfoEntity contactInfo;

    /**
     * True when this user is an account itself (parent_id is null).
     * Otherwise the user belongs to the account referenced by parent_id.
     */
    @Transient
    public boolean isAccount() {
        return parentId == null;
    }

}
