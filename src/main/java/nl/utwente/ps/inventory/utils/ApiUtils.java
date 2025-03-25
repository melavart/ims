package nl.utwente.ps.inventory.utils;

import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.collection.ItemService;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.ItemCollectionType;
import nl.utwente.ps.inventory.database.VariableType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    public CollectionDTO createItemCollection(BaseCategoryDTO category) {
        String name = UUID.randomUUID().toString();
        CollectionDTO collection = new CollectionDTO(null, name, category, ItemCollectionType.BULK, 10, 10, "A Test Collection", "Tester", "Test 5", "Table 1");
        return collectionService.createCollection(collection);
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
