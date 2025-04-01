package nl.utwente.ps.inventory.utils;

import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.collection.BaseCollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.collection.ItemService;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.ItemCollectionType;
import nl.utwente.ps.inventory.database.VariableType;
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
    @Autowired
    private ItemService itemService;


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
    public BaseCollectionDTO createItemCollectionDTO(BaseCategoryDTO category) {
        String name = UUID.randomUUID().toString();
        CollectionDTO collection = new CollectionDTO(null, name, category, ItemCollectionType.BULK, 3, 3, "A Test Collection", "Tester", "Test 5", "Table 1", new HashSet<>());
        return collectionService.createCollection(collection);
    }
    public BaseCollectionDTO createNewCollectionDTO(BaseCategoryDTO category) {
        return new BaseCollectionDTO(null, "Battery", category, ItemCollectionType.BULK, 3, 3, "a collection of batteries", "Strukton", "Zilverling 1024", "");
    }

    public ItemCollection createNewItemCollection(Category category) {
        return new ItemCollection(null, "Battery", category, ItemCollectionType.BULK, 3, 3, "a collection of batteries", "Strukton", "Zilverling 1024", "");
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
        itemService.deleteAll();
        categoryService.deleteAll();
    }
}
