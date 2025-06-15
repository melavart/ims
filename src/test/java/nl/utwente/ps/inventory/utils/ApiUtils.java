package nl.utwente.ps.inventory.utils;

import net.bytebuddy.utility.RandomString;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.borrow.BorrowRequestService;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.collection.*;
import nl.utwente.ps.inventory.api.damage.DamageService;
import nl.utwente.ps.inventory.api.projects.ProjectDTO;
import nl.utwente.ps.inventory.api.typevar.*;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserLoginDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.api.user.UserSignupDTO;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Stream;

/**
 * Service class containing functions to easily create DTO for testing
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

    @Autowired
    private UserService userService;

    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private BorrowRequestService borrowRequestService;
    @Autowired
    private DamageService damageService;

    /**
     * Create a category to use in tests
     *
     * @return a new category
     */
    public BaseCategoryDTO createCategory() {
        String name = UUID.randomUUID().toString();
        BaseCategoryDTO category = new BaseCategoryDTO(null, name);

        return categoryService.createCategory(category);
    }

    public ProjectDTO createProjectDTO(String name, UserDTO user) {
        return new ProjectDTO(null,name, 1742547171L, 1747813971L, user);
    }

    public Project createProjectEntity(String name, User user) {
        return new Project(null, name, 1742547171L, 1747813971L, user);
    }

    /**
     * Create an item collection to use in tests
     *
     * @return a new item collection
     */
    public CollectionDTO createItemCollectionDTO(BaseCategoryDTO category) {
        String name = UUID.randomUUID().toString();
        CreateCollectionDTO collection = new CreateCollectionDTO(name, category.getId(), ItemCollectionType.BULK, 3, 3, null, "A Test Collection", "Tester", "Test 5", "Table 1", new HashSet<>());
        return collectionService.createCollection(collection);
    }

    /**
     * Create an empty collection with the specified collection type
     * @param category the category
     * @param type the type of the collection
     * @return the created collection
     */
    public CollectionDTO createCollectionWithType(BaseCategoryDTO category, ItemCollectionType type) {
        String name = UUID.randomUUID().toString();

        CreateCollectionDTO collection = new CreateCollectionDTO(name, category.getId(), type, 0, 0, null, name, null, null, null, Set.of());
        return collectionService.createCollection(collection);
    }

    public CollectionDTO createNewCollectionDTO(BaseCategoryDTO category) {
        return new CollectionDTO(null, "Battery", category, ItemCollectionType.BULK, 3, 3, null, "a collection of batteries", "Strukton", "Zilverling 1024", "");
    }

    public ItemCollection createNewItemCollection(Category category) {
        return new ItemCollection(null, "Battery", category, ItemCollectionType.BULK, 3, 3, "a collection of batteries", "Strukton", "Zilverling 1024", "", null);
    }

    /**
     * Create a variable to use in tests
     *
     * @return a new variable
     */
    public VariableDTO createVariable(BaseCategoryDTO category, VariableType type) {
        String name = UUID.randomUUID().toString();
        VariableDTO variable = new VariableDTO(null, name, type);
        return categoryService.addVariable(category.getId(), variable);

    }

    /**
     * Create a TypeVar for a collection and variable
     *
     * @param itemCollection the item collection
     * @param variable       the variable to receive a value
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
     * Can be used to simulate an item collection with initialized variables
     * </p>
     *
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

            // create a typeVar value for the item collection
            typeVars.add(createTypeVar(itemCollection, variable));
        }

        return new InitializedItemCollection(category, itemCollection, variables, typeVars);
    }

    /**
     * Initialize all type vars for the given category and item collection
     *
     * @param itemCollection the item collection to assign the type vars to
     * @param variables      the list of variables to initialize
     * @return the list of created TypeVars
     */
    public List<TypeVarDTO<?>> initializeTypeVars(CollectionDTO itemCollection, List<VariableDTO> variables) {
        List<TypeVarDTO<?>> typeVars = new ArrayList<>();
        for (VariableDTO variable : variables) {
            typeVars.add(createTypeVar(itemCollection, variable));
        }
        return typeVars;
    }

    /**
     * Create a user with a specific role
     *
     * @param role the role to assign to the user
     * @return the user with the assigned role
     */
    public UserDTO createUser(Role role) {
        Random rn = new Random();

        String name = UUID.randomUUID().toString();

        // random UT id between 1000000 and 9999999
        int min = 1000000;
        int max = 10000000;
        int universityId = rn.nextInt(max - min) + min;


        UserSignupDTO signup = new UserSignupDTO(
                name + "@utwente.nl",
                "m" + universityId,
                name,
                name,
                name
        );

        UserDTO user = userService.createNewUser(signup);
        return userService.updateUserRole(roleMapper.toDTO(role), user.getId());
    }

    public UserService.LoginResponse getLoggedInUser(Role role) {
        UserDTO user = createUser(role);
        UserLoginDTO login = new UserLoginDTO(user.getEmail(), user.getFirstName());

        return userService.checkUserLogin(login).getBody();
    }

    public BorrowItemDTO createBorrowItem(UserDTO user, BaseCollectionDTO collection, Long borrowedUntil) {

        BorrowItemDTO borrow = new BorrowItemDTO(null, user.getId(), collection.getId(), null, collection.getName(), null, 1, null, borrowedUntil, null);

        return borrowItemService.createBorrowItem(borrow);
    }

    public BorrowItemDTO createBorrowItemFromCollection(UserDTO user, BaseCollectionDTO collection, Long borrowedUntil) {
        Random rn = new Random();
        Integer borrowQuantity = rn.nextInt(collection.getAvailableQuantity()) + 1;

        BorrowItemDTO borrow = new BorrowItemDTO(null, user.getId(), collection.getId(), null, collection.getName(), null, borrowQuantity, null, borrowedUntil, null);

        List<BorrowItemDTO> result = borrowItemService.createBorrowItemsWithRequest(user.getId(), List.of(borrow), null);
        return result.getFirst();
    }

    /**
     * Delete all from the database
     */
    public void deleteAll() {
        borrowItemService.deleteAll();
        borrowRequestService.deleteAll();
        itemService.deleteAll();
        typeVarService.deleteAll();
        collectionService.deleteAll();
        categoryService.deleteAll();
        userService.deleteAll();
        damageService.deleteAllDamageReports();
    }
    public BorrowItemDTO createBorrowItemForDamageReport(){
        BaseCategoryDTO category = createCategory();
        CollectionDTO collectionDTO = createCollectionWithType(category, ItemCollectionType.UNIQUE);
        ItemDTO item1 = new ItemDTO(null,null, ItemCondition.GOOD,ItemStatus.AVAILABLE);
        ItemDTO addedItem = collectionService.addUniqueItemToCollection(collectionDTO.getId(), item1);
        UserDTO userDTO = createUser(Role.ADMIN);

        // create a date a month from now
        Long borrowedUntil = createBorrowedUntilDate();
        BorrowItemDTO dto = new BorrowItemDTO(null, userDTO.getId(), collectionDTO.getId(), addedItem.getId(), collectionDTO.getName(), null, 1, null, borrowedUntil, null);
        return borrowItemService.createBorrowItem(dto);
    }

    public Long createBorrowedUntilDate(Long borrowDuration) {
        return UnixTime.getCurrentTime() + borrowDuration;
    }

    public Long createBorrowedUntilDate() {
        return UnixTime.getCurrentTime() + UnixTime.MONTH;
    }

    public List<BorrowItemDTO> createMultipleBorrowsSameItem() {
        BaseCategoryDTO category = createCategory();
        CollectionDTO collectionDTO = createCollectionWithType(category, ItemCollectionType.UNIQUE);
        ItemDTO item1 = new ItemDTO(null, collectionDTO, ItemCondition.GOOD, ItemStatus.AVAILABLE);
        ItemDTO addedItem = collectionService.addUniqueItemToCollection(collectionDTO.getId(), item1);
        UserDTO user1 = createUser(Role.ADMIN);
        UserDTO user2 = createUser(Role.ADMIN);
        UserDTO user3 = createUser(Role.ADMIN);
        UserDTO user4 = createUser(Role.ADMIN);
        UserDTO user5 = createUser(Role.ADMIN);

        Long borrowDate = UnixTime.getCurrentTime();
        Long borrowedUntilDate = createBorrowedUntilDate();

        BorrowItemDTO dto1 = new BorrowItemDTO(null, user1.getId(), collectionDTO.getId(), addedItem.getId(), collectionDTO.getName(), null, 1, borrowDate, borrowedUntilDate, null);
        BorrowItemDTO dto2 = new BorrowItemDTO(null, user2.getId(), collectionDTO.getId(), addedItem.getId(), collectionDTO.getName(), null, 1, borrowDate, borrowedUntilDate, null);
        BorrowItemDTO dto3 = new BorrowItemDTO(null, user3.getId(), collectionDTO.getId(), addedItem.getId(), collectionDTO.getName(), null, 1, borrowDate, borrowedUntilDate, null);
        BorrowItemDTO dto4 = new BorrowItemDTO(null, user4.getId(), collectionDTO.getId(), addedItem.getId(), collectionDTO.getName(), null, 1, borrowDate, borrowedUntilDate, null);
        BorrowItemDTO dto5 = new BorrowItemDTO(null, user5.getId(), collectionDTO.getId(), addedItem.getId(), collectionDTO.getName(), null, 1, borrowDate, borrowedUntilDate, null);

        BorrowItemDTO created1 = borrowItemService.createBorrowItem(dto1);
        borrowItemService.returnBorrowedItems(user1.getId(), Stream.of(created1).toList());
        BorrowItemDTO created2 = borrowItemService.createBorrowItem(dto2);
        borrowItemService.returnBorrowedItems(user2.getId(), Stream.of(created2).toList());
        BorrowItemDTO created3 = borrowItemService.createBorrowItem(dto3);
        borrowItemService.returnBorrowedItems(user3.getId(), Stream.of(created3).toList());
        BorrowItemDTO created4 = borrowItemService.createBorrowItem(dto4);
        borrowItemService.returnBorrowedItems(user4.getId(), Stream.of(created4).toList());
        BorrowItemDTO created5 = borrowItemService.createBorrowItem(dto5);
        borrowItemService.returnBorrowedItems(user5.getId(), Stream.of(created5).toList());

        return List.of(created5, created4, created3, created2, created1);
    }

    /**
     * A record storing every object created by ApiUtils::initializeItemCollection()
     *
     * @param category       the created category
     * @param itemCollection the created item collection
     * @param variables      the created variables
     * @param values         the created values for the ItemCollection
     */
    public record InitializedItemCollection(BaseCategoryDTO category, CollectionDTO itemCollection,
                                            List<VariableDTO> variables, List<TypeVarDTO<?>> values) {
    }
}
