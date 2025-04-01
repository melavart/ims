package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.supervisor.SupervisorDTO;
import nl.utwente.ps.inventory.database.Supervisor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SupervisorMapper {

    @Mapping(source = "id.userId", target = "userId")
    @Mapping(source = "id.supervisorId", target = "supervisorId")
    SupervisorDTO toDTO(Supervisor supervisor);

    @Mapping(source = "userId", target = "id.userId")
    @Mapping(source = "supervisorId", target = "id.supervisorId")
    Supervisor toEntity(SupervisorDTO supervisorDTO);

    List<SupervisorDTO> toDTOList(List<Supervisor> supervisors);
}
