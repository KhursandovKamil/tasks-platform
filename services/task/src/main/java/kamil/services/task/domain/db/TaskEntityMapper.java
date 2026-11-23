package kamil.services.task.domain.db;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import kamil.common.http.task.TaskCreateDTO;
import kamil.common.http.task.TaskDTO;

/**
 * TaskEntityMapper
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface TaskEntityMapper {

    TaskEntity toEntity(TaskCreateDTO orderDTO);

    TaskDTO toDTO(TaskEntity task);

    List<TaskDTO> toDTOs(List<TaskEntity> tasks);

}
