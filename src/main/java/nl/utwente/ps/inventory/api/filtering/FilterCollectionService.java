package nl.utwente.ps.inventory.api.filtering;


import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.itemvar.ItemVarDTO;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import nl.utwente.ps.inventory.utils.JpaSpecificationUtil;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FilterCollectionService {
    private final CollectionRepository collectionRepository;
    private final CollectionMapper collectionMapper;
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    public FilterCollectionService(CollectionRepository collectionRepository, CollectionMapper collectionMapper, CategoryService categoryService, CategoryMapper categoryMapper) {
        this.collectionRepository = collectionRepository;
        this.collectionMapper = collectionMapper;
        this.categoryService = categoryService;
        this.categoryMapper = categoryMapper;
    }


    public List<CollectionDTO> getCollectionsByKeywordSearch(String keyword) {
        return null;
    }

    public List<CollectionDTO> getCollectionsByNameSearch(String name) {
        return null;
    }

    public List<CollectionDTO> getCollectionsByVariable(ItemVarDTO variable) {
        return null;
    }

    public List<CollectionDTO> getCollectionsByMultipleVariables(List<ItemVarDTO> variables) {
        return null;
    }

    public List<CollectionDTO> searchCollectionsByFields(CollectionSearchCriteriaDTO criteria) {

        Specification<ItemCollection> spec = Specification
                .where(JpaSpecificationUtil.nameContains(criteria.getName()))
                .and(JpaSpecificationUtil.typeEquals(criteria.getType()))
                .and(JpaSpecificationUtil.availableItems(criteria.getAvailableQuantity()))
                .and(JpaSpecificationUtil.descriptionContains(criteria.getDescription()))
                .and(JpaSpecificationUtil.vendorContains(criteria.getVendor()))
                .and(JpaSpecificationUtil.roomContains(criteria.getRoom()))
                .and(JpaSpecificationUtil.positionContains(criteria.getPosition()))
                .and(JpaSpecificationUtil.projectNameContains(criteria.getProjectName()));

        return collectionMapper.collectionToDTOList(collectionRepository.findAll(spec));
    }



    public List<CollectionDTO> getCollectionsByCategory(Integer categoryId) {
        Category category =categoryMapper.categoryDTOtoCategory(categoryService.getCategoryById(categoryId));
        List<ItemCollection> collections = collectionRepository.getCollectionsByCategory(category);
        return collectionMapper.collectionToDTOList(collections);
    }
}
