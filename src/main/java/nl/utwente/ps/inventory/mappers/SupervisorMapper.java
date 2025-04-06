package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.supervisor.SupervisorDTO;
import nl.utwente.ps.inventory.database.Supervisor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SupervisorMapper {

    @Mapping(source = "id.guestId", target = "guestId")
    @Mapping(source = "id.employeeId", target = "employeeId")
    SupervisorDTO toDTO(Supervisor supervisor);

    @Mapping(source = "guestId", target = "id.guestId")
    @Mapping(source = "employeeId", target = "id.employeeId")
    Supervisor toEntity(SupervisorDTO supervisorDTO);

    List<SupervisorDTO> toDTOList(List<Supervisor> supervisors);
}
