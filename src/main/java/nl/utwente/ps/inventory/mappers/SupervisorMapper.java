package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.supervisor.SupervisorDTO;
import nl.utwente.ps.inventory.database.Supervisor;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.Optional;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SupervisorMapper {

    SupervisorDTO toDTO(Supervisor supervisor);

    Supervisor toEntity(SupervisorDTO supervisorDTO);

    List<SupervisorDTO> toDTOList(List<Supervisor> supervisors);
}
