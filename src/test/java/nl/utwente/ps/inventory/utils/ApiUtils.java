package nl.utwente.ps.inventory.utils;

import net.bytebuddy.utility.RandomString;
import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.collection.ItemService;
import nl.utwente.ps.inventory.api.collection.CollectionVarDTO;
import nl.utwente.ps.inventory.api.typevar.*;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.ItemCollectionType;
import nl.utwente.ps.inventory.database.VariableType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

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
    @Transactional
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
        CollectionVarDTO collection = new CollectionVarDTO(null, name, category, ItemCollectionType.BULK, 3, 3, "A Test Collection", "Tester", "Test 5", "Table 1", new HashSet<>());
        return collectionService.createCollection(collection);
    }
    public CollectionDTO createNewCollectionDTO(BaseCategoryDTO category) {
        return new CollectionDTO(null, "Battery", category, ItemCollectionType.BULK, 3, 3, "a collection of batteries", "Strukton", "Zilverling 1024", "");
    }

    public ItemCollection createNewItemCollection(Category category) {
        return new ItemCollection(null, "Battery", category, ItemCollectionType.BULK, 3, 3, "a collection of batteries", "Strukton", "Zilverling 1024", "", null);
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
     * Create a TypeVar for a collection and variable
     * @param itemCollection the item collection
     * @param variable the variable to receive a value
     * @return a new TypeVar
     */
    public TypeVarDTO<?> createTypeVar(CollectionDTO itemCollection, VariableDTO variable) {

        Random rn = new Random();

        TypeVarDTO<?> typeVar;
        switch (variable.getType()) {
            case BOOL -> typeVar = new BoolVarDTO(rn.nextBoolean());
            case INT -> typeVar = new IntVarDTO(rn.nextInt());
            case DOUBLE -> typeVar = new DoubleVarDTO(rn.nextDouble());
            case STRING -> typeVar = new StringVarDTO(RandomString.make());
            default -> throw new IllegalStateException("TypeVar is not implemented for type: " + variable.getType());
        }

        return typeVarService.createTypeVar(itemCollection, variable, typeVar);
    }

    /**
     * Create everything that relates to a BULK item collection.
     * <p>
     *     Can be used to simulate a item collection with initialized variables
     * </p>
     * @return a InitializedItemCollection record holding all the created objects
     */
    public InitializedItemCollection initializeItemCollection() {
        Random rn = new Random();

        BaseCategoryDTO category = createCategory();
        CollectionDTO itemCollection = createItemCollectionDTO(category);


        List<VariableDTO> variables = new ArrayList<>();
        List<TypeVarDTO<?>> typeVars = new ArrayList<>();

        // number of variables assigned to the category in range 5-25
        int nVars = rn.nextInt(25) + 5;
        for (int i = 0; i < nVars; i++) {
            // get a random variable type
            int typeValue = rn.nextInt(3);
            VariableType type = VariableType.fromValue(typeValue);

            // create the variable
            VariableDTO variable = createVariable(category, type);
            variables.add(variable);

            // create a typevar value for the item collection
            typeVars.add(createTypeVar(itemCollection, variable));
        }

        return new InitializedItemCollection(category, itemCollection, variables, typeVars);
    }

    /**
     * Initialize all type vars for the given category and item collection
     * @param itemCollection the item collection to assing the type vars to
     * @param variables the list of variables to initialize
     * @return the list of created TypeVars
     */
    public List<TypeVarDTO<?>> initializeTypeVars(CollectionDTO itemCollection, List<VariableDTO> variables) {
        List<TypeVarDTO<?>> typeVars = new ArrayList<>();
        for(VariableDTO variable : variables) {
            typeVars.add(createTypeVar(itemCollection, variable));
        }
        return typeVars;
    }


    /**
     * A record storing every object created by ApiUtils::initializeItemCollection()
     * @param category the created category
     * @param itemCollection the created item collection
     * @param variables the created variables
     * @param values the created values for the ItemCollection
     */
    public record InitializedItemCollection(BaseCategoryDTO category, CollectionDTO itemCollection, List<VariableDTO> variables, List<TypeVarDTO<?>> values) {}

    /**
     * Delete all from the database
     */
    public void deleteAll() {
        borrowItemService.deleteAll();
        itemService.deleteAll();
        typeVarService.deleteAll();
        collectionService.deleteAll();
        categoryService.deleteAll();
    }
}
