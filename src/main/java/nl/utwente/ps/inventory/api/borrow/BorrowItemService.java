package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.collection.ItemService;
import nl.utwente.ps.inventory.api.exception.BorrowItemNotFoundException;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.mappers.ItemMapper;
import nl.utwente.ps.inventory.mappers.ItemMapperImpl;
import nl.utwente.ps.inventory.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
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
    private final ItemMapperImpl itemMapper;

    @Transactional
    public BorrowItem convertDTOToEntity(BorrowItemDTO dto) {
        BorrowItem borrowItem = borrowItemMapper.borrowItemDTOToBorrowItem(dto);
        borrowItem.setUser(userRepository.findById(dto.getUserId()).orElse(null));
        borrowItem.setItemCollection(itemCollectionRepository.findById(dto.getItemCollectionId()).orElse(null));

        borrowItem.setItem(dto.getItemId() != null ? itemRepository.findById(dto.getItemId()).orElse(null) : null);
        borrowItem.setRequest(dto.getRequestId() != null ? requestRepository.findById(dto.getRequestId()).orElse(null) : null);

        return borrowItem;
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

    @Transactional
    public BorrowItemDTO getBorrowItemById(Integer id) {
        BorrowItem borrowItem = borrowItemRepository.findById(id)
                .orElseThrow(() -> new BorrowItemNotFoundException(id));
        return borrowItemMapper.borrowItemToBorrowItemDTO(borrowItem);
    }

    @Transactional
    public BorrowItemDTO createBorrowItem(BorrowItemDTO borrowItemDTO) {
        CollectionDTO itemCollection = itemCollectionService.getCollectionById(borrowItemDTO.getItemCollectionId());
        if (itemCollection == null) {
            throw new IllegalArgumentException("Item collection with ID " + borrowItemDTO.getItemCollectionId() + " does not exist.");
        }

        if (itemCollection.getAvailableQuantity() < 1 || itemCollection.getAvailableQuantity() < borrowItemDTO.getQuantity()) {
            throw new IllegalArgumentException("Quantity must be greater than or equal to 1.");
        }

        ItemDTO item = null;
        if (itemCollection.getType() == ItemCollectionType.UNIQUE) {
            item = itemService.getItemById(borrowItemDTO.getItemId());
            if (item == null) {
                throw new IllegalArgumentException("Item with ID " + borrowItemDTO.getItemId() + " does not exist.");
            }
            if (item.getStatus() != ItemStatus.AVAILABLE) {
                throw new IllegalArgumentException("Item with ID " + borrowItemDTO.getItemId() + " is not available now");
            }
        }

        BorrowItem borrowItem = convertDTOToEntity(borrowItemDTO);
        BorrowItem savedBorrowItem = borrowItemRepository.save(borrowItem);

        if (itemCollection.getType() == ItemCollectionType.UNIQUE && item != null) {
            item.setStatus(ItemStatus.BORROWED);
            itemService.updateItem(item.getId(), item);
        }

        if (itemCollection.getType() == ItemCollectionType.BULK || itemCollection.getType() == ItemCollectionType.UNIQUE) {
            itemCollection.setAvailableQuantity(itemCollection.getAvailableQuantity() - borrowItem.getQuantity());
            itemCollectionService.updateCollectionAvailableQuantity(itemCollection.getId(), itemCollection.getAvailableQuantity());
        }

        return borrowItemMapper.borrowItemToBorrowItemDTO(savedBorrowItem);
    }

    @Transactional
    public BorrowItemDTO updateBorrowItem(Integer borrowedItemId, BorrowItemDTO updatedBorrowItemDTO) {
        BorrowItem existingBorrowItem = borrowItemRepository.findById(borrowedItemId)
                .orElseThrow(() -> new BorrowItemNotFoundException(borrowedItemId));

        BorrowItem updatedBorrowItem = convertDTOToEntity(updatedBorrowItemDTO);
        existingBorrowItem.setUser(updatedBorrowItem.getUser());
        existingBorrowItem.setItemCollection(updatedBorrowItem.getItemCollection());
        existingBorrowItem.setItem(updatedBorrowItem.getItem());
        existingBorrowItem.setRequest(updatedBorrowItem.getRequest());
        existingBorrowItem.setQuantity(updatedBorrowItem.getQuantity());
        existingBorrowItem.setBorrowDate(updatedBorrowItem.getBorrowDate());
        existingBorrowItem.setBorrowDuration(updatedBorrowItem.getBorrowDuration());
        existingBorrowItem.setReturnDate(updatedBorrowItem.getReturnDate());

        BorrowItem savedBorrowItem = borrowItemRepository.save(existingBorrowItem);
        return borrowItemMapper.borrowItemToBorrowItemDTO(savedBorrowItem);
    }

    @Transactional
    public void deleteBorrowItem(Integer borrowItemId) {
        BorrowItem borrowItem = borrowItemRepository.findById(borrowItemId)
                .orElseThrow(() -> new BorrowItemNotFoundException(borrowItemId));

        Item item = borrowItem.getItem();
        ItemCollection itemCollection = borrowItem.getItemCollection();

        if (itemCollection == null) {
            throw new IllegalArgumentException("Item collection does not exist.");
        }

        if (item != null) {
            item.setStatus(ItemStatus.AVAILABLE);
            itemService.updateItem(item.getId(), itemMapper.itemToItemDTO((item)));
        }

        itemCollection.setAvailableQuantity(itemCollection.getAvailableQuantity() + borrowItem.getQuantity());
        itemCollectionService.updateCollectionAvailableQuantity(itemCollection.getId(), itemCollection.getAvailableQuantity());

        borrowItemRepository.deleteById(borrowItemId);
    }

    @Transactional
    public List<BorrowItemDTO> getBorrowItemsByCollectionId(Integer collectionId, Integer numberOfItems, Integer userId) {
        // Fetch the collection by ID
        CollectionDTO collection = itemCollectionService.getCollectionById(collectionId);
        if (collection == null) {
            throw new IllegalArgumentException("Collection with ID " + collectionId + " does not exist.");
        }
        if(collection.getAvailableQuantity() < numberOfItems) {
            throw new IllegalArgumentException("Collection with ID" + collectionId +"does not have enough available Items");
        }

        // List to store borrowed items
        List<BorrowItemDTO> borrowedItems = new ArrayList<>();

        // Handle different collection types: UNIQUE, BULK, and INFINITE
        if (collection.getType() == ItemCollectionType.UNIQUE) {

            // Fetch available items in the collection
            List<ItemDTO> availableItems = itemService.getItemsByCollection(collection);

            // Borrow the first available item
            for (ItemDTO item : availableItems) {
                if (item.getStatus() == ItemStatus.AVAILABLE && numberOfItems > 0) {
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
    public List<BorrowItemDTO> borrowItemsByCollectionAndQuantity(Integer collectionId, Integer numberOfItems, Integer userId) {
        // Fetch the collection by ID
        CollectionDTO collection = itemCollectionService.getCollectionById(collectionId);
        if (collection == null) {
            throw new IllegalArgumentException("Collection with ID " + collectionId + " does not exist.");
        }
        if(collection.getAvailableQuantity() < numberOfItems) {
            throw new IllegalArgumentException("Collection with ID" + collectionId +"does not have enough available Items");
        }

        // List to store borrowed items
        List<BorrowItemDTO> borrowedItems = new ArrayList<>();

        // Handle different collection types: UNIQUE, BULK, and INFINITE
        if (collection.getType() == ItemCollectionType.UNIQUE) {

            // Fetch available items in the collection
            List<ItemDTO> availableItems = itemService.getItemsByCollection(collection);

            // Borrow the first available item
            for (ItemDTO item : availableItems) {
                if (item.getStatus() == ItemStatus.AVAILABLE && numberOfItems > 0) {
                    BorrowItemDTO borrowItemDTO = new BorrowItemDTO();
                    borrowItemDTO.setItemCollectionId(collectionId);
                    borrowItemDTO.setUserId(userId);
                    borrowItemDTO.setItemId(item.getId());
                    borrowItemDTO.setQuantity(1);
                    borrowedItems.add(createBorrowItem(borrowItemDTO));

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
                borrowedItems.add(createBorrowItem(borrowItemDTO));
                // Stop if we've borrowed enough items
            }
        }
//        } else if (collection.getType() == ItemCollectionType.INFINITE) {
//            // For infinite collections, there's no limit on how many items can be borrowed
//            // No need to check available quantity or item status as items are always available
//            List<ItemDTO> availableItems = itemService.getItemsByCollection(collection);
//
//            // Borrow the requested number of items from the collection
//            for (ItemDTO item : availableItems) {
//                if (numberOfItems > 0) {
//                    BorrowItemDTO borrowItemDTO = new BorrowItemDTO();
//                    borrowItemDTO.setItemCollectionId(collectionId);
//                    borrowItemDTO.setUserId(userId);
//                    borrowItemDTO.setItemId(item.getId());
//                    borrowedItems.add(createBorrowItem(borrowItemDTO));
//
//                    // Decrease the required number of items
//                    numberOfItems--;
//
//                    // Stop if we've borrowed enough items
//                    if (numberOfItems == 0) {
//                        break;
//                    }
//                }
//            }
//        }

        // If not enough items were available in non-infinite cases, throw an exception
//        if (numberOfItems > 0 && collection.getType() != ItemCollectionType.INFINITE) {
//            throw new IllegalArgumentException("Not enough available items to fulfill the request. Borrowed: "
//                    + borrowedItems.size() + ", Requested: " + (borrowedItems.size() + numberOfItems));
//        }
        return borrowedItems;
    }

    @Transactional
    public void deleteAll() {
        borrowItemRepository.deleteAll();
    }

    /**
     * Deletes all items associated with a specific request ID.
     *
     * @param requestId the ID of the request
     */
    @Transactional
    public void deleteAllByRequestId(Integer requestId) {
        borrowItemRepository.deleteAllByRequestId(requestId);
    }

}
