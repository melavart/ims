package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = {VariableMapper.class}, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    @Named("toCategoryDTO")
    CategoryDTO categoryToCategoryDTO(Category category);

    @Named("toBaseCategoryDTO")
    BaseCategoryDTO categoryToBaseCategoryDTO(Category category);

    Category categoryDTOtoCategory(BaseCategoryDTO categoryDTO);

    VariableDTO variableToVariableDTO(Variable variable);

    Variable variableDTOtoVariable(VariableDTO variableDTO);

    Variable variableDTOToVariable(VariableDTO var);

}
