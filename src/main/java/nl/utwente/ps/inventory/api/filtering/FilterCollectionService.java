package nl.utwente.ps.inventory.api.filtering;


import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.itemvar.ItemVarDTO;
import nl.utwente.ps.inventory.api.itemvar.ItemVarService;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import nl.utwente.ps.inventory.utils.JpaSpecificationUtil;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.validation.ObjectError;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FilterCollectionService {
    private final CollectionRepository collectionRepository;
    private final CollectionMapper collectionMapper;
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;
    private final ItemVarService itemVarService;
    private final CollectionService collectionService;
    private final TypeVarService typeVarService;

    public FilterCollectionService(CollectionRepository collectionRepository, CollectionMapper collectionMapper, CategoryService categoryService, CategoryMapper categoryMapper, ItemVarService itemVarService, CollectionService collectionService, TypeVarService typeVarService) {
        this.collectionRepository = collectionRepository;
        this.collectionMapper = collectionMapper;
        this.categoryService = categoryService;
        this.categoryMapper = categoryMapper;
        this.itemVarService = itemVarService;
        this.collectionService = collectionService;
        this.typeVarService = typeVarService;
    }


    public List<CollectionDTO> getCollectionsByKeywordSearch(String keyword) {
        return null;
    }

    public Set<CollectionDTO> getCollectionsByMultipleVariables(List<FilterVarDTO> variables) {
        Set<CollectionDTO> collections =new HashSet<>();
        for (FilterVarDTO filterVarDTO : variables) {
            List<CollectionDTO> varCollections = new ArrayList<>();
            Set<? extends TypeVarDTO<?>> vars = typeVarService.getTypeVarsByValue(filterVarDTO);
            for (TypeVarDTO<?> var : vars) {
                varCollections.add(collectionService.getCollectionById(var.getId().getItemId()));
            }
            if (collections.isEmpty()) {
               collections.addAll(varCollections);
            }
            else {
                collections.retainAll(varCollections);
            }
        }
        return collections;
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
