package nl.utwente.ps.inventory.api.filtering;


import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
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


    public List<CollectionDTO> getCollectionsByCategory(Integer categoryId) {
        Category category =categoryMapper.categoryDTOtoCategory(categoryService.getCategoryById(categoryId));
        List<ItemCollection> collections = collectionRepository.getCollectionsByCategoryIgnoreCase(category);
        return collectionMapper.collectionToDTOList(collections);
    }
}
