package nl.utwente.ps.inventory.utils;

import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.collection.BaseCollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.collection.CreateCollectionDTO;
import nl.utwente.ps.inventory.api.projects.ProjectDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.UUID;

/**
 * Service class containing functions to easily create DTO's for testing
 */
@Service
public class ApiUtils {

    @Autowired
    private TypeVarService typeVarService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CollectionService collectionService;

    @Autowired
    private BorrowItemService borrowItemService;


    /**
     * Create a category to use in tests
     * @return a new category
     */
    public BaseCategoryDTO createCategory() {
        String name = UUID.randomUUID().toString();
        BaseCategoryDTO category = new BaseCategoryDTO(null, name);

        return categoryService.createCategory(category);
    }


    /**
     * Create an item collection to use in tests
     * @return a new item collection
     */
    public CollectionDTO createItemCollectionDTO(BaseCategoryDTO category) {
        String name = UUID.randomUUID().toString();
        CreateCollectionDTO collection = new CreateCollectionDTO(name, category.getId(), ItemCollectionType.BULK,3,3, null, "A Test Collection", "Tester", "Test 5", "Table 1", new HashSet<>());
        return collectionService.createCollection(collection);
    }
    public CollectionDTO createNewCollectionDTO(BaseCategoryDTO category) {
        return new CollectionDTO(null,"Battery",category, ItemCollectionType.BULK,0, 3,new ProjectDTO(), "a collection of batteries", "Strukton", "Zilverling 1024", "");
    }

    public ItemCollection createItemCollection(Category category) {
        return new ItemCollection(null, "Battery",category, ItemCollectionType.BULK,0, 3, "a collection of batteries", "Strukton", "Zilverling 1024", "", new Project());
    }

    /**
     * Create a variable to use in tests
     * @return a new variable
     */
    public VariableDTO createVariable(BaseCategoryDTO category, VariableType type) {
        String name = UUID.randomUUID().toString();
        VariableDTO variable = new VariableDTO(null, name, type);
        return categoryService.addVariable(category, variable);

    }

    /**
     * Delete all from the database
     */
    public void deleteAll() {
        typeVarService.deleteAll();
        borrowItemService.deleteAll();
        collectionService.deleteAll();
        categoryService.deleteAll();
    }
}
