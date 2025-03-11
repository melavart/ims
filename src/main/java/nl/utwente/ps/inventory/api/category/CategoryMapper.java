package nl.utwente.ps.inventory.api.category;

import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import org.mapstruct.Mapper;

@Mapper
public interface CategoryMapper {

    CategoryDTO categoryToCategoryDTO(Category category);
    BaseCategoryDTO categoryToBaseCategoryDTO(Category category);

    Category categoryDTOtoCategory(CategoryDTO categoryDTO);

    VariableDTO variableToVariableDTO(Variable variable);
    Variable variableDTOtoVariable(VariableDTO variableDTO);

}
