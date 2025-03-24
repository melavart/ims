package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowedItems")
public class BorrowItemController {

    private final BorrowItemService borrowItemService;
    private final BorrowRequestService borrowRequestService;

    /**
     * Get all BorrowItems for a specific user.
     */
    @GetMapping("/")
    public List<BorrowItemDTO> getAllBorrowedItemsByUserId(@RequestParam("userId") Integer userId) {
//        // Get the authenticated user's ID
//        Integer authenticatedUserId = getAuthenticatedUserId();
//
//        // Check if the userId matches the authenticated user's ID
//        if (!userId.equals(authenticatedUserId)) {
//            throw new SecurityException("Access denied: You can only view your own borrowed items.");
//        }

        return borrowItemService.getAllBorrowItemsByUserId(userId);
    }

    /**
     * Get a specific BorrowItem by its ID.
     */
    @GetMapping("/item")
    public BorrowItemDTO getBorrowedItem(@RequestParam("itemId") Integer itemId) {
//        // Get the authenticated user's ID
//        Integer authenticatedUserId = getAuthenticatedUserId();
//
//        // Retrieve the BorrowRequest and validate the userId
//        BorrowRequestDTO request = borrowRequestService.getBorrowRequestById(itemId);
//        if (!request.getUserId().equals(authenticatedUserId)) {
//            throw new SecurityException("Access denied: You are not authorized to access this item.");
//        }

        return borrowItemService.getBorrowItemById(itemId);
    }

    /**
     * Get all BorrowItems for a specific BorrowRequest.
     */
    @GetMapping("/request")
    public List<BorrowItemDTO> getAllBorrowItemsByRequestId(@RequestParam("requestId") Integer requestId) {
//        // Get the authenticated user's ID
//        Integer authenticatedUserId = getAuthenticatedUserId();
//
//        // Retrieve the BorrowRequest and validate the userId
//        BorrowRequestDTO request = borrowRequestService.getBorrowRequestById(requestId);
//        if (!request.getUserId().equals(authenticatedUserId)) {
//            throw new SecurityException("Access denied: You are not authorized to access this request.");
//        }

        return borrowItemService.getAllBorrowItemsByRequestId(requestId);
    }

    /**
     * Add a new BorrowItem to a specific BorrowRequest.
     */
    @PostMapping
    public BorrowItemDTO addBorrowItem(@RequestParam("requestId") Integer requestId, @RequestBody BorrowItemDTO body) {
//        // Get the authenticated user's ID
//        Integer authenticatedUserId = getAuthenticatedUserId();
//
//        // Retrieve the BorrowRequest and validate the userId
//        BorrowRequestDTO request = borrowRequestService.getBorrowRequestById(requestId);
//        if (!request.getUserId().equals(authenticatedUserId)) {
//            throw new SecurityException("Access denied: You are not authorized to add items to this request.");
//        }

        return borrowItemService.createBorrowItem(body);
    }

    /**
     * Update a BorrowItem by its ID.
     */
    @PutMapping
    public BorrowItemDTO updateBorrowItem(@RequestParam("requestId") Integer requestId, @RequestParam("borrowedItemId") Integer borrowedItemId, @RequestBody BorrowItemDTO body) {
//        // Get the authenticated user's ID
//        Integer authenticatedUserId = getAuthenticatedUserId();
//
//        // Retrieve the BorrowItem and validate the userId
//        BorrowItemDTO existingItem = borrowItemService.getBorrowItemById(borrowedItemId);
//        BorrowRequestDTO request = borrowRequestService.getBorrowRequestById(existingItem.getRequestId());
//        if (!request.getUserId().equals(authenticatedUserId) || !request.getId().equals(requestId)) {
//            throw new SecurityException("Access denied: You are not authorized to update this item.");
//        }

        return borrowItemService.updateBorrowItem(borrowedItemId, body);
    }

    /**
     * Delete a BorrowItem by its ID.
     */
    @DeleteMapping
    public void deleteBorrowItem(@RequestParam("requestId") Integer requestId, @RequestParam("borrowedItemId") Integer borrowedItemId) {
//        // Get the authenticated user's ID
//        Integer authenticatedUserId = getAuthenticatedUserId();
//
//        // Retrieve the BorrowRequest and validate the userId
//        BorrowRequestDTO request = borrowRequestService.getBorrowRequestById(requestId);
//        if (!request.getUserId().equals(authenticatedUserId)) {
//            throw new SecurityException("Access denied: You are not authorized to delete items from this request.");
//        }

        borrowItemService.deleteBorrowItem(borrowedItemId);
    }

    /**
     * Helper method to get the authenticated user's ID.
     */
    private Integer getAuthenticatedUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return Integer.parseInt(authentication.getName()); // Assuming the userId is stored as the username
    }
}