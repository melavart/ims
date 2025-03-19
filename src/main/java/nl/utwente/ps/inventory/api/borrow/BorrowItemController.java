package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.collection.ItemService;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.database.BorrowRequest;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowItems")
public class BorrowItemController {

    private final BorrowItemService borrowItemService;
    private final BorrowRequestService borrowRequestService;
    private final ItemService itemService;
    private final UserRepository userRepository;

    /**
     * Get all BorrowItems for a specific BorrowRequest.
     */
    @GetMapping("/{itemId}")
    public BorrowItemDTO getBorrowItems(@PathVariable Integer itemId) {
        BorrowRequestDTO request = borrowRequestService.getBorrowRequestById(itemId);
        return borrowItemService.getBorrowItemById(itemId);
    }

    @GetMapping("/{requestId}")
    public List<BorrowItemDTO> getAllBorrowItemsByRequestId(@PathVariable Integer requestId) {
        return borrowItemService.getAllBorrowItemsByRequestId(requestId);
    }

    /**
     * Add a new BorrowItem to a specific BorrowRequest.
     */
    @PostMapping("/{requestId}")
    public BorrowItemDTO addBorrowItem(@PathVariable Integer requestId, @RequestBody BorrowItemDTO body) {
        return borrowItemService.createBorrowItem(body);
    }

//    /**
//     * Update an existing BorrowItem.
//     */
//    @PutMapping("/{requestId}/{itemId}")
//    public BorrowItemDTO updateBorrowItem(@PathVariable Integer requestId, @PathVariable Integer itemId, @RequestBody BorrowItemDTO body) {
//        BorrowRequest request = borrowRequestService.getBorrowRequestById(requestId);
//
//        User user = userRepository.findById(body.getUserId())
//                .orElseThrow(() -> new UserNotFoundException(body.getUserId()));
//
//        ItemCollection itemCollection = request.getItemCollection(); // Assuming this is part of the request
//        Item item = request.getItem(); // Assuming this is part of the request
//
//        BorrowItem borrowItem = body.createBorrowItem(user, itemCollection, item, request);
//        BorrowItem updatedItem = borrowItemService.updateBorrowItem(itemId, borrowItem);
//
//        return new BorrowItemDTO(updatedItem);
//    }

    /**
     * Delete a BorrowItem by its ID.
     */
    @DeleteMapping("/{requestId}/{itemId}")
    public void deleteBorrowItem(@PathVariable Integer requestId, @PathVariable Integer borrowitemId) {
        borrowItemService.deleteBorrowItem(borrowitemId);
    }
}