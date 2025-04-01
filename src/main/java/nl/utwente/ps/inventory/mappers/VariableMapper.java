package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.database.Variable;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VariableMapper {
    VariableDTO variableToVariableDTO(Variable var);
    Variable variableDTOToVariable(VariableDTO var);

}
