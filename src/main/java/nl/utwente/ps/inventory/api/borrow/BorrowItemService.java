package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.collection.*;
import nl.utwente.ps.inventory.api.exception.BorrowItemNotFoundException;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.mappers.UserMapper;
import nl.utwente.ps.inventory.repository.BorrowItemRepository;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BorrowItemService {

    private final ItemService itemService;
    private final CollectionService itemCollectionService;
    private final BorrowItemRepository borrowItemRepository;
    private final BorrowItemMapper borrowItemMapper;
    private final UserService userService;
    private final CollectionService collectionService;
    private final UserMapper userMapper;

    public BorrowItem convertDTOToEntity(BorrowItemDTO dto) {
        return borrowItemMapper.toEntity(dto);
    }

    @Transactional
    public List<BorrowItemDTO> getAllBorrowItemsByUserId(Integer userId) {
        return borrowItemMapper.toDTOList(borrowItemRepository.findAllByUserId(userId));
    }

    @Transactional
    public List<BorrowItemDTO> getAllBorrowItemsByRequestId(Integer requestId) {
        return borrowItemMapper.toDTOList(borrowItemRepository.findAllByRequestId(requestId));
    }

    public BorrowItemDTO getBorrowItemById(Integer id) {
        BorrowItem borrowItem = borrowItemRepository.findById(id)
                .orElseThrow(() -> new BorrowItemNotFoundException(id));
        return borrowItemMapper.toDTO(borrowItem);
    }

    @Transactional
    public BorrowItemDTO getBorrowItemByItemId(Integer id) {
        BorrowItem borrowItem = borrowItemRepository.findBorrowItemByItemId(id);
        return borrowItemMapper.toDTO(borrowItem);
    }

    @Transactional
    public BorrowItemDTO createBorrowItem(BorrowItemDTO borrowItemDTO) {
        borrowItemDTO.setId(null);

        UserDTO user = userService.findUserById(borrowItemDTO.getUserId());

        CollectionDTO itemCollection = itemCollectionService.getCollectionById(borrowItemDTO.getItemCollectionId());
        borrowItemDTO.setItemName(itemCollection.getName());

        // validate the request if it exists
        // TODO validate the request somewhere before this function is called
        // otherwise there is an issue with circular dependencies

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

        BorrowItem borrowItem = convertDTOToEntity(borrowItemDTO);
        BorrowItem savedBorrowItem = borrowItemRepository.save(borrowItem);

        return borrowItemMapper.toDTO(savedBorrowItem);
    }

    @Transactional
    public BorrowItemDTO updateBorrowedUntilDate(Integer borrowItemId, Long borrowedUntil) {
        BorrowItemDTO borrowItem = getBorrowItemById(borrowItemId);
        UserDTO user = userService.findUserById(borrowItem.getUserId());

        borrowItem.setBorrowedUntil(borrowedUntil);
        validateBorrowedUntilDate(borrowItem, user);

        BorrowItem savedBorrowItem = borrowItemRepository.save(borrowItemMapper.toEntity(borrowItem));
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
        if ((user.getRole() == Role.GUEST && borrowDuration > UnixTime.MONTH * 3) || borrowDuration > UnixTime.MONTH * 6) {
            throw new InvalidBorrowException("The borrow duration is longer than the maximum allowed borrow time");
        }
    }

    @Transactional
    public void deleteBorrowItem(Integer borrowItemId) {
        BorrowItemDTO borrowItem = getBorrowItemById(borrowItemId);

        returnBorrowItemInCollection(borrowItem);

        borrowItemRepository.deleteById(borrowItemId);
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

    /**
     * Return a borrow item in the system
     *
     * @param user         the user who returned the item
     * @param borrowItemId the ID of the borrowed item
     * @return the borrow item with its return date
     */
    public BorrowItemDTO returnBorrowItem(UserDTO user, Integer borrowItemId) {
        BorrowItemDTO borrowItem = getBorrowItemById(borrowItemId);

        // validate the user
        if (!borrowItem.getUserId().equals(user.getId())) {
            throw new InvalidBorrowException("User with id " + user.getId() + " has not borrowed the given item");
        }

        if (borrowItem.getReturnDate() != null) {
            throw new InvalidBorrowException("The borrow item has already be returned");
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

        Long borrowDate = UnixTime.getCurrentTime();
        // List to store borrowed items
        List<BorrowItemDTO> borrowedItems = new ArrayList<>();
        BorrowItemDTO borrowItemDTO;

        // Handle different collection types: UNIQUE, BULK, and INFINITE
        if (collection.getType() == ItemCollectionType.UNIQUE) {

            // Fetch available items in the collection
            Map<ItemCondition, List<ItemDTO>> availableItems = itemService.getItemsByCollectionAndCondition(collection);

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

                    // Stop if the requested number of items is fulfilled
                    if (borrowedItems.size() >= quantity) break;
                }
                if (borrowedItems.size() >= quantity) break;
            }
        } else {

            borrowItemDTO = new BorrowItemDTO(
                    null,
                    user.getId(),
                    collection.getId(),
                    null,
                    collection.getName(),
                    null,
                    quantity,
                    borrowDate,
                    null,
                    null
            );
            borrowedItems.add(borrowItemDTO);
        }


        return borrowedItems;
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
    public void deleteAll() {
        List<BorrowItem> allBorrowItems = borrowItemRepository.findAll();
        for (BorrowItem borrowItem : allBorrowItems) {
            deleteBorrowItem(borrowItem.getId());
        }
    }

    /**
     * Deletes all items associated with a specific request ID.
     *
     * @param requestId the ID of the request
     */
    @Transactional
    public void deleteAllByRequestId(Integer requestId) {
        List<BorrowItem> borrowItemsByRequestId = borrowItemRepository.findAllByRequestId(requestId);
        for (BorrowItem borrowItem : borrowItemsByRequestId) {
            deleteBorrowItem(borrowItem.getId());
        }
    }

    @Transactional
    public List<UserDTO> findUsersWithBorrowItems() {

        // Map the filtered users to DTOs
        return userMapper.toDTOList(borrowItemRepository.findAllUsersWithBorrowedItems());
    }
}
