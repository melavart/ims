package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowItems")
public class BorrowItemController {

    private static final Logger logger = LoggerFactory.getLogger(BorrowItemController.class);
    private final BorrowItemService borrowItemService;
    private final EmailService emailService;
    private final UserService userService;
    private final BorrowRequestService borrowRequestService;

    /**
     * Get all BorrowItems for a specific user.
     */
    @GetMapping("/")
    public List<BorrowItemDTO> getBorrowedItems() {
        Integer userId = userService.getUserIdFromSession();
        return borrowItemService.getBorrowedItemsByUser(userId);
    }

    /**
     * Get all BorrowItems for a specific user.
     */
    @GetMapping("/returned")
    public List<BorrowItemDTO> getReturnedItems() {
        Integer userId = userService.getUserIdFromSession();
        return borrowItemService.getReturnedItemsByUser(userId);
    }

    @PostMapping("/")
    @PreAuthorize("hasAuthority('Employee')")
    public List<BorrowItemDTO> addBorrowItems(@RequestBody List<BorrowItemDTO> body) {

        Integer userId = userService.getUserIdFromSession();
        UserDTO user = userService.findUserById(userId);

        List<BorrowItemDTO> successfullyAddedItems = borrowItemService.createBorrowItemsWithRequest(userId, body, null);

        try {
            emailService.sendBorrowed(user, successfullyAddedItems);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return successfullyAddedItems;
    }

    /**
     * Update a BorrowItem by its ID.
     */
    @PutMapping("/")
    public List<BorrowItemDTO> updateBorrowedUntilDates(@RequestBody List<BorrowItemDTO> body) {
        if (body.isEmpty()) {
            throw new InvalidBorrowException("List cannot be empty");
        }

        Integer userId = userService.getUserIdFromSession();

        // Return the updated items if no errors, its transactional so if anything fails
        // all will be restored
        return borrowItemService.updateBorrowedUntilDates(body, userId);
    }

    /**
     * Get a specific BorrowItem by its ID.
     */
    @GetMapping("/borrowedItem")
    public BorrowItemDTO getBorrowedItemByItemId(@RequestParam("borrowedItemId") Integer itemId) {
        return borrowItemService.getBorrowItemByItemId(itemId);
    }

    /**
     * Get all BorrowItems for a specific BorrowRequest.
     */
    @GetMapping("/request")
    public List<BorrowItemDTO> getAllBorrowItemsByRequestId(@RequestParam("requestId") Integer requestId) {
        return borrowRequestService.getAllBorrowItemsByRequestId(requestId);
    }

    @GetMapping("/availableitems")
    public List<ItemDTO> getAllAvailableItemsByCollectionId(@RequestParam("collectionId") Integer collectionId) {
        return borrowItemService.getAllAvailableItemsByCollectionId(collectionId);
    }

    @GetMapping("/borrow")
    public List<BorrowItemDTO> borrowItemsByCollectionId(@RequestParam Integer collectionId,
            @RequestParam Integer numberOfItems) {

        return borrowItemService.getBorrowItemsByCollection(collectionId, numberOfItems,
                userService.getUserIdFromSession());
    }

    @PostMapping("/findByUser")
    @PreAuthorize("hasAuthority('Admin')")
    public List<BorrowItemDTO> getBorrowedItemsByUser(@RequestBody Integer userId) {
        // Optional: Validate user exists
        UserDTO user = userService.findUserById(userId);
        return borrowItemService.getBorrowedItemsByUser(user.getId());
    }

    @PostMapping("/findByUser/returned")
    @PreAuthorize("hasAuthority('Admin')")
    public List<BorrowItemDTO> getReturnedItemsByUser(@RequestBody Integer userId) {
        // Optional: Validate user exists
        UserDTO user = userService.findUserById(userId);
        return borrowItemService.getReturnedItemsByUser(user.getId());
    }

    /**
     * Return the given items
     */
    @PostMapping("/return")
    public List<BorrowItemDTO> returnItems(@RequestBody List<BorrowItemDTO> items) {
        if (items.isEmpty()) {
            throw new InvalidBorrowException("List cannot be empty");
        }

        Integer userId = userService.getUserIdFromSession();
        UserDTO user = userService.findUserById(userId);

        List<BorrowItemDTO> returnedItems = borrowItemService.returnBorrowedItems(userId, items);

        try {
            // only send the non-null items via email
            List<BorrowItemDTO> nonNullItems = returnedItems.stream().filter(Objects::nonNull).toList();
            emailService.sendReturned(user, nonNullItems);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return returnedItems;
    }

    /**
     * Remove borrowed item
     */
    @DeleteMapping("/{borrowedItemId}")
    @PreAuthorize("hasAuthority('Admin')")
    public void deleteBorrowItem(@PathVariable Integer borrowedItemId) {
        borrowItemService.deleteBorrowItem(borrowedItemId);
    }

    @GetMapping("/history")
    @PreAuthorize("hasAuthority('Admin')")
    public List<BorrowItemDTO> getBorrowItemHistory(@RequestParam Integer collectionId,
            @RequestParam(required = false) Integer itemId) {
        return borrowItemService.getBorrowItemHistory(collectionId, itemId);
    }

}