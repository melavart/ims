package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.database.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = {VariableMapper.class}, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    @Named("toCategoryDTO")
    CategoryDTO toCategoryDTO(Category category);

    @Named("toBaseCategoryDTO")
    BaseCategoryDTO toBaseCategoryDTO(Category category);

    Category toEntity(BaseCategoryDTO categoryDTO);

}
