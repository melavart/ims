package nl.utwente.ps.inventory.api.category;

import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    CategoryDTO categoryToCategoryDTO(Category category);

    BaseCategoryDTO categoryToBaseCategoryDTO(Category category);

    Category categoryDTOtoCategory(BaseCategoryDTO categoryDTO);

    VariableDTO variableToVariableDTO(Variable variable);

    Variable variableDTOtoVariable(VariableDTO variableDTO);

}
