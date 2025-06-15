package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.database.Variable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VariableMapper {
    VariableDTO variableToVariableDTO(Variable variable);

    @Mapping(target = "category", ignore = true)
    Variable variableDTOToVariable(VariableDTO variable);

}
