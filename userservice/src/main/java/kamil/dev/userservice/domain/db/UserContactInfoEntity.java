package kamil.dev.userservice.domain.db;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import kamil.dev.common.db.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;

/**
 * UserContactInfoEntity
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "user_contact_info")
public class UserContactInfoEntity extends BaseEntity {

    @Column(name = "email", nullable = false, updatable = true, unique = true)
    private String email;

    @Column(name = "phone", nullable = true, updatable = true)
    private String phone;

    @Column(name = "address", nullable = true, updatable = true)
    private String address;

    @Column(name = "country_code", nullable = true, updatable = true)
    private String countryCode;

    @Column(name = "city", nullable = true, updatable = true)
    private String city;

    @OneToOne(mappedBy = "contactInfo")
    private UserEntity user;

}
