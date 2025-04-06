package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.database.Variable;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)

public interface VariableMapper {

    VariableDTO variableToVariableDTO(Variable variable);

    Variable variableDTOtoVariable(VariableDTO variableDTO);

}
