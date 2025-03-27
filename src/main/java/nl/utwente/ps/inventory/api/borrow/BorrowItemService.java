package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.collection.ItemService;
import nl.utwente.ps.inventory.api.exception.BorrowItemNotFoundException;
import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.ItemStatus;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.repository.BorrowItemRepository;
import nl.utwente.ps.inventory.repository.ItemRepository;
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

    public List<BorrowItemDTO> getAllBorrowItemsByUserId(Integer userId) {
        return borrowItemRepository.findAllByUserId(userId)
                .stream()
                .map(borrowItemMapper::borrowItemToBorrowItemDTO)
                .collect(Collectors.toList());
    }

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

//    public List<BorrowItemDTO> borrowItemsByCollection(Integer collectionId, Integer numberOfItems) {
//        // Fetch the collection by ID
//        CollectionDTO collection = itemCollectionService.getCollectionById(collectionId);
//
//        // Check if the requested number of items is valid
//        if (numberOfItems <= 0 || numberOfItems > collection.getAvailableQuantity()) {
//            throw new IllegalArgumentException("Invalid number of items requested. Available items: " + collection.getAvailableQuantity());
//        }
//
//        // Fetch all items in the collection
//        List<ItemDTO> availableItems = itemService.getItemsByCollection(collection);
//
//        // List to store borrowed items
//        List<BorrowItemDTO> borrowedItems = new ArrayList<>();
//
//        // Iterate through the items and borrow until the required number is fulfilled
//        for (ItemDTO item : availableItems) {
//            if (item.getStatus() == ItemStatus.AVAILABLE) { // Check if the item is available
//                BorrowItemDTO borrowItemDTO = new BorrowItemDTO();
//                borrowItemDTO.setItemCollectionId(collectionId);
//                borrowItemDTO.setUserId(userId);
//
//                borrowItemDTO.setItemId(item.getId());
//                // Set additional fields as needed
//
//                // Create the borrow item
//                borrowedItems.add(createBorrowItem(borrowItemDTO));
//
//                // Decrease the required number of items
//                numberOfItems--;
//
//                // Stop if we have borrowed enough items
//                if (numberOfItems == 0) {
//                    break;
//                }
//            }
//        }
//
//        // If not enough items were available, throw an exception
//        if (numberOfItems > 0) {
//            throw new IllegalArgumentException("Not enough available items to fulfill the request. Borrowed: "
//                    + borrowedItems.size() + ", Requested: " + (borrowedItems.size() + numberOfItems));
//        }
//
//        // Update the collection's available quantity
//        collection.setAvailableQuantity(collection.getAvailableQuantity() - borrowedItems.size());
//        itemCollectionRepository.save(collection);
//
//        return borrowedItems;
//    }

    public BorrowItemDTO createBorrowItem(BorrowItemDTO borrowItemDTO) {

        CollectionDTO itemCollection = itemCollectionService.getCollectionById(borrowItemDTO.getItemCollectionId());
        ItemDTO item = itemService.getItemById(borrowItemDTO.getItemId());
        if (itemCollection == null) {
            throw new IllegalArgumentException("Item collection with ID " + borrowItemDTO.getItemCollectionId() + " does not exist.");
        }

        if ( item == null) {
            throw new IllegalArgumentException("Item with ID " + borrowItemDTO.getItemId() + " does not exist.");
        }

        if (itemCollection.getAvailableQuantity() < 1) {
            throw new IllegalArgumentException("Quantity must be greater than or equal to 1.");
        }

        BorrowItem borrowItem = borrowItemMapper.borrowItemDTOToBorrowItem(borrowItemDTO);

        BorrowItem savedBorrowItem = borrowItemRepository.save(borrowItem);

        itemCollection.setAvailableQuantity(itemCollection.getAvailableQuantity() - 1);
        itemCollectionService.updateCollectionAvailableQuantity(itemCollection.getId(), itemCollection.getAvailableQuantity());

        item.setStatus(ItemStatus.BORROWED);
        itemService.updateItem(item.getId(), item);

        return borrowItemMapper.borrowItemToBorrowItemDTO(savedBorrowItem);
    }

    public BorrowItemDTO updateBorrowItem(Integer borrowedItemId, BorrowItemDTO updatedBorrowItemDTO) {
        BorrowItem existingBorrowItem = borrowItemRepository.findById(borrowedItemId)
                .orElseThrow(() -> new BorrowItemNotFoundException(borrowedItemId));

        BorrowItem updatedBorrowItem = borrowItemMapper.borrowItemDTOToBorrowItem(updatedBorrowItemDTO);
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

    public void deleteBorrowItem(Integer id) {

        ItemDTO item = itemService.getItemById(id);
        CollectionDTO itemCollection = itemCollectionService.getCollectionById(item.getItemCollection().getId());
        if (itemCollection == null) {
            throw new IllegalArgumentException("Item collection with ID " + item.getItemCollection().getId() + " does not exist.");
        }
        if (item == null) {
            throw new IllegalArgumentException("Item with ID " + item.getId() + " does not exist.");
        }

        itemCollection.setAvailableQuantity(itemCollection.getAvailableQuantity() + 1);
        itemCollectionService.updateCollectionAvailableQuantity(itemCollection.getId(), itemCollection.getAvailableQuantity());

        borrowItemRepository.deleteById(id);
    }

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
