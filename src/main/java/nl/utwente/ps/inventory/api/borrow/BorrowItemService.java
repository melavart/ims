package nl.utwente.ps.inventory.api.borrow;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.collection.*;
import nl.utwente.ps.inventory.api.exception.BorrowItemNotFoundException;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowException;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowItemException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.mappers.UserMapper;
import nl.utwente.ps.inventory.repository.BorrowItemRepository;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class BorrowItemService {

    public static final int MAX_EXTENSION_DAYS = UnixTime.DAYS_IN_MONTH;
    public static final Long MAX_GUEST_DURATION = 3 * UnixTime.MONTH;
    public static final Long MAX_EMPLOYEE_DURATION = 6 * UnixTime.MONTH;


    private final ItemService itemService;
    private final CollectionService itemCollectionService;
    private final BorrowItemRepository borrowItemRepository;
    private final BorrowItemMapper borrowItemMapper;
    private final UserService userService;
    private final CollectionService collectionService;
    private final UserMapper userMapper;
    private final BorrowRequestService borrowRequestService;

    public BorrowItemService(ItemService itemService, CollectionService itemCollectionService, BorrowItemRepository borrowItemRepository, BorrowItemMapper borrowItemMapper, UserService userService, CollectionService collectionService, UserMapper userMapper, @Lazy BorrowRequestService borrowRequestService) {
        this.itemService = itemService;
        this.itemCollectionService = itemCollectionService;
        this.borrowItemRepository = borrowItemRepository;
        this.borrowItemMapper = borrowItemMapper;
        this.userService = userService;
        this.collectionService = collectionService;
        this.userMapper = userMapper;
        this.borrowRequestService = borrowRequestService;
    }

    @Transactional
    public List<BorrowItemDTO> getBorrowedItemsByUser(Integer userId) {
        UserDTO user = userService.findUserById(userId);
        List<BorrowItemDTO> borrowItems = borrowItemMapper.toDTOList(
                borrowItemRepository.findAllByUserIdAndReturnDateIsNull(user.getId())
        );

        borrowItems.removeIf(item -> {
            if (item.getRequestId() != null) {
                BorrowRequestDTO borrowRequest = borrowRequestService.getBorrowRequestById(item.getRequestId());
                return borrowRequest.getStatus() != ResponseStatus.APPROVED;
            }
            return false;
        });

        return borrowItems;
    }

    @Transactional
    public List<BorrowItemDTO> getReturnedItemsByUser(Integer userId) {
        UserDTO user = userService.findUserById(userId);
        List<BorrowItemDTO> borrowItems = borrowItemMapper.toDTOList(borrowItemRepository.findAllByUserIdAndReturnDateIsNotNull(user.getId()));
        borrowItems.removeIf(item -> {
            if (item.getRequestId() != null) {
                BorrowRequestDTO borrowRequest = borrowRequestService.getBorrowRequestById(item.getRequestId());
                return borrowRequest.getStatus() != ResponseStatus.APPROVED;
            }
            return false;
        });
        return borrowItems;
    }

    public BorrowItemDTO getBorrowItemById(Integer id) {
        BorrowItem borrowItem = borrowItemRepository.findById(id)
                .orElseThrow(() -> new BorrowItemNotFoundException(id));
        if(borrowItem.getRequest() != null && borrowItem.getRequest().getStatus() != ResponseStatus.APPROVED) {
            return null;
        }
        return borrowItemMapper.toDTO(borrowItem);
    }

    public BorrowItemDTO getBorrowItemByItemId(Integer id) {
        BaseCollectionDTO collection = itemService.getItemById(id).getItemCollection();
        List<BorrowItem> borrowItems = borrowItemRepository.findAllByItemCollectionIdAndItemIdOrderByIdDesc(collection.getId(),id);
        borrowItems.removeIf(item -> {
            if (item.getRequest() != null) {
                return item.getRequest().getStatus() != ResponseStatus.APPROVED;
            }
            return false;
        });
        return borrowItemMapper.toDTO(borrowItems.getFirst());
    }

    @Transactional
    public List<BorrowItemDTO> createBorrowItemsWithRequest(Integer userId, List<BorrowItemDTO> borrowItems, BorrowRequestDTO request) {
        UserDTO user = userService.findUserById(userId);

        List<BorrowItemDTO> successfullyAddedItems = new ArrayList<>();

        Integer requestId = null;
        if (request != null) requestId = request.getId();

        for (int i = 0; i < borrowItems.size(); i++) {
            try {
                BorrowItemDTO item = borrowItems.get(i);
                item.setUserId(user.getId());
                item.setRequestId(requestId);

                BorrowItemDTO createdItem = createBorrowItem(item);
                successfullyAddedItems.add(createdItem);
            } catch (Exception e) {
                // throw an exception
                throw new InvalidBorrowItemException(i, e);
            }
        }

        return successfullyAddedItems;
    }

    public BorrowItemDTO createBorrowItem(BorrowItemDTO borrowItemDTO) {
        borrowItemDTO.setId(null);

        UserDTO user = userService.findUserById(borrowItemDTO.getUserId());

        CollectionDTO itemCollection = itemCollectionService.getCollectionById(borrowItemDTO.getItemCollectionId());
        borrowItemDTO.setItemName(itemCollection.getName());

        Integer available = itemCollection.getAvailableQuantity();
        if (borrowItemDTO.getQuantity() <= 0) {
            throw new InvalidBorrowException("Quantity must be greater than 0");
        }
        if (borrowItemDTO.getQuantity() > available) {
            throw new InvalidBorrowException("Quantity must be less or equal to the available quantity");
        }

        // make sure the time is set
        borrowItemDTO.setBorrowDate(UnixTime.getCurrentTime());
        // created items cannot be returned
        borrowItemDTO.setReturnDate(null);

        validateBorrowedUntilDate(borrowItemDTO, user);

        if (itemCollection.getType() == ItemCollectionType.UNIQUE) {

            ItemDTO item = itemService.getItemById(borrowItemDTO.getItemId());

            if (item.getStatus() == ItemStatus.BORROWED) {
                throw new InvalidBorrowException("Item with ID " + borrowItemDTO.getItemId() + " is already borrowed");
            }

            item.setStatus(ItemStatus.BORROWED);
            itemService.updateItem(item.getId(), item);
        }

        if (itemCollection.getType() == ItemCollectionType.BULK || itemCollection.getType() == ItemCollectionType.UNIQUE) {
            itemCollection.setAvailableQuantity(itemCollection.getAvailableQuantity() - borrowItemDTO.getQuantity());
            itemCollectionService.updateCollectionAvailableQuantity(itemCollection.getId(), itemCollection.getAvailableQuantity());
        }

        BorrowItem borrowItem = borrowItemMapper.toEntity(borrowItemDTO);
        BorrowItem savedBorrowItem = borrowItemRepository.save(borrowItem);

        return borrowItemMapper.toDTO(savedBorrowItem);
    }

    /**
     * Validates the borrowedUntil date in the given borrowItemDTO
     *
     * @param borrowItemDTO the item to validate
     * @param user          the user who borrowed the item
     * @throws InvalidBorrowException if the borrowed until date is not valid
     */
    public void validateBorrowedUntilDate(BorrowItemDTO borrowItemDTO, UserDTO user) throws InvalidBorrowException {
        if (borrowItemDTO.getBorrowedUntil() == null) {
            throw new InvalidBorrowException("Borrowed Until date cannot be null");
        }

        long borrowDuration = borrowItemDTO.getBorrowedUntil() - borrowItemDTO.getBorrowDate();
        if (borrowDuration <= 0) {
            throw new InvalidBorrowException("The borrowed until date cannot be before the borrow date");
        }

        // guests max 3 months, employee and admin max of 6 months
        if ((user.getRole() == Role.GUEST && borrowDuration > MAX_GUEST_DURATION) || borrowDuration > MAX_EMPLOYEE_DURATION) {
            throw new InvalidBorrowException("The borrow duration is longer than the maximum allowed borrow time");
        }
    }


    @Transactional
    public void deleteBorrowItem(Integer borrowItemId) {
        BorrowItemDTO borrowItem = getBorrowItemById(borrowItemId);
        deleteBorrowItemInternal(borrowItem);

    }

    /**
     * Delete a borrow item and return it to the collection.
     * This function is not transactional and should only be called by a transactional method
     *
     * @param borrowItemDTO the item to return
     */
    private void deleteBorrowItemInternal(BorrowItemDTO borrowItemDTO) {
        returnBorrowItemInCollection(borrowItemDTO);
        borrowItemRepository.deleteById(borrowItemDTO.getId());
    }

    /**
     * Returns the given borrow item to its collection
     *
     * @param borrowItem the item to return
     */
    private void returnBorrowItemInCollection(BorrowItemDTO borrowItem) {
        BaseCollectionDTO itemCollection = collectionService.getCollectionById(borrowItem.getItemCollectionId());

        if (borrowItem.getItemId() != null) {
            ItemDTO item = itemService.getItemById(borrowItem.getItemId());
            item.setStatus(ItemStatus.AVAILABLE);
            itemService.updateItem(item.getId(), item);
        }

        if (itemCollection.getType() == ItemCollectionType.UNIQUE || itemCollection.getType() == ItemCollectionType.BULK) {
            itemCollection.setAvailableQuantity(itemCollection.getAvailableQuantity() + borrowItem.getQuantity());
            itemCollectionService.updateCollectionAvailableQuantity(itemCollection.getId(), itemCollection.getAvailableQuantity());
        }
    }

    @Transactional
    public List<BorrowItemDTO> returnBorrowedItems(Integer userId, List<BorrowItemDTO> borrowedItems) {
        UserDTO user = userService.findUserById(userId);

        List<BorrowItemDTO> returnedItems = new ArrayList<>();
        for (int i = 0; i < borrowedItems.size(); i++) {
            try {
                BorrowItemDTO item = borrowedItems.get(i);
                returnedItems.add(returnBorrowItem(user, item.getId()));
            } catch (Exception e) {
                // some error occurred for this specific item
                throw new InvalidBorrowItemException(i, e);
            }
        }

        return returnedItems;
    }

    /**
     * Return a borrow item in the system
     *
     * @param user         the user who returned the item
     * @param borrowItemId the ID of the borrowed item
     * @return the borrow item with its return date
     */
    private BorrowItemDTO returnBorrowItem(UserDTO user, Integer borrowItemId) {
        BorrowItemDTO borrowItem = getBorrowItemById(borrowItemId);

        // validate the user
        if (!borrowItem.getUserId().equals(user.getId())) {
            throw new InvalidBorrowException("User with id " + user.getId() + " has not borrowed the given item");
        }

        if (borrowItem.getReturnDate() != null) {
            throw new InvalidBorrowException("The borrow item has already been returned");
        }

        Long currentTime = UnixTime.getCurrentTime();
        if (borrowItem.getBorrowDate() > currentTime) {
            throw new InvalidBorrowException("The borrow item cannot be returned before it has been borrowed");
        }
        // set the return date
        borrowItem.setReturnDate(UnixTime.getCurrentTime());

        // return the borrowed item to its collection
        returnBorrowItemInCollection(borrowItem);

        // store the updated item
        return borrowItemMapper.toDTO(borrowItemRepository.save(borrowItemMapper.toEntity(borrowItem)));
    }

    @Transactional
    public List<BorrowItemDTO> getBorrowItemsByCollection(Integer collectionId, Integer quantity, Integer userId) {
        UserDTO user = userService.findUserById(userId);

        // Fetch the collection by ID
        CollectionDTO collection = itemCollectionService.getCollectionById(collectionId);
        if (quantity <= 0) {
            throw new InvalidBorrowException("Number of items must be greater than 0");
        }

        if (collection.getType() != ItemCollectionType.INFINITE && quantity >= collection.getAvailableQuantity()) {
            throw new InvalidBorrowException("Collection with ID" + collectionId + " does not have enough available Items");
        }

        if (collection.getType() == ItemCollectionType.UNIQUE) {
            // get the required quantity of unique items from the collection
            return getItemsFromUniqueCollection(user, collection, quantity);
        }

        // return something with 1 item for bulk and infinite since it only requires a quantity
        BorrowItemDTO borrowItemDTO = new BorrowItemDTO(
                null,
                user.getId(),
                collection.getId(),
                null,
                collection.getName(),
                null,
                quantity,
                null,
                null,
                null
        );
        return List.of(borrowItemDTO);
    }

    private List<BorrowItemDTO> getItemsFromUniqueCollection(UserDTO user, CollectionDTO collection, Integer quantity) {
        // ensure the given collection is unique
        if (collection.getType() != ItemCollectionType.UNIQUE) {
            throw new InvalidBorrowException("The given collection is not unique");
        }

        // Fetch available items in the collection
        Map<ItemCondition, List<ItemDTO>> availableItems = itemService.getItemsByCollectionAndCondition(collection);
        BorrowItemDTO borrowItemDTO;
        List<BorrowItemDTO> borrowedItems = new ArrayList<>();

        // first iterate over all the good items, then broken and last damaged
        for (ItemCondition c : ItemCondition.values()) {
            for (ItemDTO item : availableItems.get(c)) {
                if (item.getStatus() != ItemStatus.AVAILABLE) continue;

                borrowItemDTO = new BorrowItemDTO(
                        null,
                        user.getId(),
                        collection.getId(),
                        item.getId(),
                        collection.getName(),
                        null,
                        1,
                        null,
                        null,
                        null
                );
                borrowedItems.add(borrowItemDTO);

                // return all the items
                if (borrowedItems.size() >= quantity) return borrowedItems;
            }
            // also break out of the outer loop
            if (borrowedItems.size() >= quantity) break;
        }

        // should be impossible to reach, but you never know
        throw new InvalidBorrowException("Collection with ID" + collection.getId() + " does not have enough available Items");
    }

    @Transactional
    public List<ItemDTO> getAllAvailableItemsByCollectionId(Integer collectionId) {
        // Fetch the collection by ID
        CollectionDTO collection = itemCollectionService.getCollectionById(collectionId);
        if (collection == null) {
            throw new IllegalArgumentException("Collection with ID " + collectionId + " does not exist.");
        }

        // List to store available items
        List<ItemDTO> availableItems = new ArrayList<>();

        // Fetch all items in the collection
        List<ItemDTO> allItemsInCollection = itemService.getItemsByCollection(collection);

        // Filter for available items only
        for (ItemDTO item : allItemsInCollection) {
            if (item.getStatus() == ItemStatus.AVAILABLE) {
                availableItems.add(item);
            }
        }

        return availableItems;
    }

    @Transactional
    public List<UserDTO> findUsersWithBorrowItems() {

        // Map the filtered users to DTOs
        return userMapper.toDTOList(borrowItemRepository.findAllUsersWithBorrowedItems());
    }

    @Transactional
    public void deleteAll() {
        borrowItemRepository.deleteAll();
    }

    /**
     * Get the history of a borrowed item(collection) in order of last borrowed first (id desc)
     * @param collectionId the ID of the collection
     * @param itemId the ID of the item (can be null)
     * @return the item history
     */
    public List<BorrowItemDTO> getBorrowItemHistory(@NonNull Integer collectionId, Integer itemId) {
        CollectionDTO collection = itemCollectionService.getCollectionById(collectionId);

        // only check if the itemId is valid when it is nonnull
        if (itemId != null) {
            ItemDTO item = itemService.getItemById(itemId);
            itemId = item.getId();
        }

        List<BorrowItem> items = borrowItemRepository.findAllByItemCollectionIdAndItemIdOrderByIdDesc(
                collection.getId(), itemId);
        return borrowItemMapper.toDTOList(items);
    }

    public BorrowItemDTO extendBorrowDuration(Integer userId, Integer borrowItemId, Integer days) {
        UserDTO user = userService.findUserById(userId);
        BorrowItemDTO borrowItem = getBorrowItemById(borrowItemId);

        if (!borrowItem.getUserId().equals(user.getId())) {
            throw new InvalidBorrowException("User does not belong to this borrow item");
        }

        if (days < 1 || days > MAX_EXTENSION_DAYS) {
            throw new InvalidBorrowException("Invalid duration. A borrow can be extended up to " + MAX_EXTENSION_DAYS + " days");
        }

        try {
            // validate the current borrowed until date
            validateBorrowedUntilDate(borrowItem, user);
        } catch (InvalidBorrowException e) {
            // the current borrowed until date is larger than the maximum borrow duration
            // however this only checks for the max borrow duration,
            // so it is possible to extend multiple times until the max borrow duration is reached
            throw new InvalidBorrowException("It is not possible to extend a borrow multiple times");
        }

        // increase the borrow date by the amount of days
        Long duration = days * UnixTime.DAY;
        Long newReturnedDate = borrowItem.getBorrowedUntil() + duration;
        borrowItem.setBorrowedUntil(newReturnedDate);

        BorrowItem savedBorrowItem = borrowItemRepository.save(borrowItemMapper.toEntity(borrowItem));
        return borrowItemMapper.toDTO(savedBorrowItem);

    }
}
