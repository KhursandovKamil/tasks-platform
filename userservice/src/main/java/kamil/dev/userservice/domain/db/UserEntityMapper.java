package kamil.dev.userservice.domain.db;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import kamil.dev.common.http.user.UserCreateDTO;
import kamil.dev.common.http.user.UserDTO;
import kamil.dev.common.http.user.UserWithContactInfoDTO;

/**
 * UserEntityMapper
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserEntityMapper {

    UserEntity toEntity(UserCreateDTO userDTO);

    @Mapping(target = "isAccount", expression = "java(user.getParentId() == null)")
    UserDTO toDTO(UserEntity user);

    @Mapping(source = "contactInfo.email", target = "email")
    @Mapping(source = "contactInfo.phone", target = "phone")
    @Mapping(source = "contactInfo.address", target = "address")
    @Mapping(source = "contactInfo.countryCode", target = "countryCode")
    @Mapping(source = "contactInfo.city", target = "city")
    UserWithContactInfoDTO toWithContactInfoDTO(UserEntity user);

    List<UserDTO> toDTOs(List<UserEntity> users);

}
