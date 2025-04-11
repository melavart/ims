package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.collection.*;
import nl.utwente.ps.inventory.api.exception.BorrowItemNotFoundException;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowException;
import nl.utwente.ps.inventory.api.order.InvalidOrderException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.mappers.ItemMapper;
import nl.utwente.ps.inventory.repository.*;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BorrowItemService {

    private final ItemService itemService;
    private final CollectionService itemCollectionService;
    private final BorrowItemRepository borrowItemRepository;
    private final BorrowItemMapper borrowItemMapper;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final CollectionRepository itemCollectionRepository;
    private final BorrowRequestRepository requestRepository;
    private final ItemMapper itemMapper;
    private final UserService userService;
    private final CollectionService collectionService;
    private final BorrowRequestService borrowRequestService;

    public BorrowItem convertDTOToEntity(BorrowItemDTO dto) {
        return borrowItemMapper.borrowItemDTOToBorrowItem(dto);
    }

    @Transactional
    public List<BorrowItemDTO> getAllBorrowItemsByUserId(Integer userId) {
        return borrowItemRepository.findAllByUserId(userId)
                .stream()
                .map(borrowItemMapper::borrowItemToBorrowItemDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<BorrowItemDTO> getAllBorrowItemsByRequestId(Integer requestId) {
        return borrowItemRepository.findAllByRequestId(requestId)
                .stream()
                .map(borrowItemMapper::borrowItemToBorrowItemDTO)
                .collect(Collectors.toList());
    }

    public BorrowItemDTO getBorrowItemById(Integer id) {
        BorrowItem borrowItem = borrowItemRepository.findById(id)
                .orElseThrow(() -> new BorrowItemNotFoundException(id));
        return borrowItemMapper.borrowItemToBorrowItemDTO(borrowItem);
    }

    @Transactional
    public BorrowItemDTO getBorrowItemByItemId(Integer id) {
        BorrowItem borrowItem = borrowItemRepository.findBorrowItemByItemId(id);
        return borrowItemMapper.borrowItemToBorrowItemDTO(borrowItem);
    }

    @Transactional
    public BorrowItemDTO createBorrowItem(BorrowItemDTO borrowItemDTO) {
        borrowItemDTO.setId(null);
        UserDTO user = userService.findUserById(borrowItemDTO.getUserId());
        CollectionDTO itemCollection = itemCollectionService.getCollectionById(borrowItemDTO.getItemCollectionId());
        borrowItemDTO.setItemName(itemCollection.getName());

        // validate the request if it exists
        if (borrowItemDTO.getRequestId() != null) {
            borrowRequestService.getBorrowRequestById(borrowItemDTO.getRequestId());
        }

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


        long borrowDuration = borrowItemDTO.getBorrowedUntil() - borrowItemDTO.getBorrowDate();
        if (borrowDuration <= 0) {
            throw new InvalidBorrowException("The borrowed until date cannot be before the borrow date");
        }

        // guests max 3 months, employee and admin max of 6 months
        if ((user.getRole() == Role.GUEST && borrowDuration > UnixTime.MONTH*3) || borrowDuration > UnixTime.MONTH*6) {
            throw new InvalidBorrowException("The borrow duration is longer than the maximum allowed borrow time");
        }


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



        return borrowItemMapper.borrowItemToBorrowItemDTO(savedBorrowItem);
    }

    @Transactional
    @Deprecated(forRemoval = true)
    public BorrowItemDTO updateBorrowItem(BorrowItemDTO updatedBorrowItemDTO) {
        BorrowItem existingBorrowItem = borrowItemRepository.findById(updatedBorrowItemDTO.getId())
                .orElseThrow(() -> new BorrowItemNotFoundException(updatedBorrowItemDTO.getId()));

        BorrowItem updatedBorrowItem = convertDTOToEntity(updatedBorrowItemDTO);
        existingBorrowItem.setUser(updatedBorrowItem.getUser());
        existingBorrowItem.setItemCollection(updatedBorrowItem.getItemCollection());
        existingBorrowItem.setItem(updatedBorrowItem.getItem());
        existingBorrowItem.setRequest(updatedBorrowItem.getRequest());
        existingBorrowItem.setQuantity(updatedBorrowItem.getQuantity());
        existingBorrowItem.setBorrowDate(updatedBorrowItem.getBorrowDate());
        existingBorrowItem.setBorrowedUntil(updatedBorrowItem.getBorrowedUntil());
        existingBorrowItem.setReturnDate(updatedBorrowItem.getReturnDate());

        BorrowItem savedBorrowItem = borrowItemRepository.save(existingBorrowItem);
        return borrowItemMapper.borrowItemToBorrowItemDTO(savedBorrowItem);
    }

    @Transactional
    public void deleteBorrowItem(Integer borrowItemId) {
        BorrowItemDTO borrowItem = getBorrowItemById(borrowItemId);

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

        borrowItemRepository.deleteById(borrowItemId);
    }

    @Transactional
    public List<BorrowItemDTO> getBorrowItemsByCollectionId(Integer collectionId, Integer numberOfItems, Integer userId) {
        // Fetch the collection by ID
        CollectionDTO collection = itemCollectionService.getCollectionById(collectionId);
        if (numberOfItems <= 0) {
            throw new InvalidBorrowException("Number of items must be greater than 0");
        }

        if(collection.getAvailableQuantity() < numberOfItems) {
            throw new InvalidBorrowException("Collection with ID" + collectionId +"does not have enough available Items");
        }

        // List to store borrowed items
        List<BorrowItemDTO> borrowedItems = new ArrayList<>();

        // Handle different collection types: UNIQUE, BULK, and INFINITE
        if (collection.getType() == ItemCollectionType.UNIQUE) {

            // Fetch available items in the collection
            Map<ItemCondition, List<ItemDTO>> availableItems = new EnumMap<>(ItemCondition.class);
            for (ItemDTO item : itemService.getItemsByCollection(collection)) {
                availableItems.computeIfAbsent(item.getCondition(), i -> new ArrayList<>()).add(item);
            }


            for (ItemCondition c : ItemCondition.values()) {
                for (ItemDTO item : availableItems.get(c)) {
                    if (item.getStatus() != ItemStatus.AVAILABLE) continue;

                    BorrowItemDTO borrowItemDTO = new BorrowItemDTO();
                    borrowItemDTO.setItemCollectionId(collectionId);
                    borrowItemDTO.setUserId(userId);
                    borrowItemDTO.setItemId(item.getId());
                    borrowItemDTO.setQuantity(1);
                    borrowedItems.add(borrowItemDTO);

                    // Stop if the requested number of items is fulfilled
                    numberOfItems--;

                    if(numberOfItems == 0){
                        break;
                    }
                }
            }
        } else if (collection.getType() == ItemCollectionType.BULK) {
            if (numberOfItems > 0) {
                BorrowItemDTO borrowItemDTO = new BorrowItemDTO();
                borrowItemDTO.setItemCollectionId(collectionId);
                borrowItemDTO.setUserId(userId);
                borrowItemDTO.setQuantity(numberOfItems);
                borrowedItems.add(borrowItemDTO);
                // Stop if we've borrowed enough items
            }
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

//    @Transactional
//    public List<BorrowItemDTO> borrowItemsByCollectionAndQuantity(Integer collectionId, Integer numberOfItems, Integer userId) {
//        // Fetch the collection by ID
//        CollectionDTO collection = itemCollectionService.getCollectionById(collectionId);
//        if (collection == null) {
//            throw new IllegalArgumentException("Collection with ID " + collectionId + " does not exist.");
//        }
//        if (collection.getAvailableQuantity() < numberOfItems) {
//            throw new IllegalArgumentException("Collection with ID" + collectionId + "does not have enough available Items");
//        }
//
//        // List to store borrowed items
//        List<BorrowItemDTO> borrowedItems = new ArrayList<>();
//
//        // Handle different collection types: UNIQUE, BULK, and INFINITE
//        if (collection.getType() == ItemCollectionType.UNIQUE) {
//
//            // Fetch available items in the collection
//            List<ItemDTO> availableItems = itemService.getItemsByCollection(collection);
//
//            // Borrow the first available item
//            for (ItemDTO item : availableItems) {
//                if (item.getStatus() == ItemStatus.AVAILABLE && numberOfItems > 0) {
//                    BorrowItemDTO borrowItemDTO = new BorrowItemDTO();
//                    borrowItemDTO.setItemCollectionId(collectionId);
//                    borrowItemDTO.setUserId(userId);
//                    borrowItemDTO.setItemId(item.getId());
//                    borrowItemDTO.setQuantity(1);
//                    borrowedItems.add(createBorrowItem(borrowItemDTO));
//
//                    // Stop if the requested number of items is fulfilled
//                    numberOfItems--;
//
//                    if (numberOfItems == 0) {
//                        break;
//                    }
//                }
//            }
//        } else if (collection.getType() == ItemCollectionType.BULK) {
//            if (numberOfItems > 0) {
//                BorrowItemDTO borrowItemDTO = new BorrowItemDTO();
//                borrowItemDTO.setItemCollectionId(collectionId);
//                borrowItemDTO.setUserId(userId);
//                borrowItemDTO.setQuantity(numberOfItems);
//                borrowedItems.add(createBorrowItem(borrowItemDTO));
//                // Stop if we've borrowed enough items
//            }
//        }
//        return borrowedItems;
//    }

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
}
