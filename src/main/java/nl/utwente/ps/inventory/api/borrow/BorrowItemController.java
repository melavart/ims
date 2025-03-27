package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowedItems")
public class BorrowItemController {

    private final BorrowItemService borrowItemService;

    /**
     * Get all BorrowItems for a specific user.
     */
    @GetMapping("/")
    public List<BorrowItemDTO> getAllBorrowedItemsByUserId(@RequestParam("userId") Integer userId) {
        return borrowItemService.getAllBorrowItemsByUserId(userId);
    }

    /**
     * Get a specific BorrowItem by its ID.
     */
    @GetMapping("/item")
    public BorrowItemDTO getBorrowedItem(@RequestParam("itemId") Integer itemId) {
        return borrowItemService.getBorrowItemById(itemId);
    }

    /**
     * Get all BorrowItems for a specific BorrowRequest.
     */
    @GetMapping("/request")
    public List<BorrowItemDTO> getAllBorrowItemsByRequestId(@RequestParam("requestId") Integer requestId) {
        return borrowItemService.getAllBorrowItemsByRequestId(requestId);
    }

//    @PostMapping("/collection")
//    public List<BorrowItemDTO> borrowItemsByCollection(
//            @RequestParam("collectionId") Integer collectionId,
//            @RequestParam("numberOfItems") Integer numberOfItems) {
//        return borrowItemService.borrowItemsByCollection(collectionId, numberOfItems);
//    }

    @PostMapping
    public List<BorrowItemDTO> addBorrowItems(@RequestParam("requestId") Integer requestId, @RequestBody List<BorrowItemDTO> body) {
        return body.stream()
                .map(borrowItemService::createBorrowItem)
                .toList();
    }

    /**
     * Update a BorrowItem by its ID.
     */
    @PutMapping
    public BorrowItemDTO updateBorrowItem(@RequestParam("requestId") Integer requestId, @RequestParam("borrowedItemId") Integer borrowedItemId, @RequestBody BorrowItemDTO body) {

        return borrowItemService.updateBorrowItem(borrowedItemId, body);
    }

    /**
     * Delete a BorrowItem by its ID.
     */
    @DeleteMapping
    public void deleteBorrowItem(@RequestParam("requestId") Integer requestId, @RequestParam("borrowedItemId") Integer borrowedItemId) {
        borrowItemService.deleteBorrowItem(borrowedItemId);
    }
}