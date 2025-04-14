package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowException;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowItemException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowItems")
public class BorrowItemController {

    private final BorrowItemService borrowItemService;
    private final EmailService emailService;
    private final UserService userService;


    private static final Logger logger = LoggerFactory.getLogger(BorrowItemController.class);

    /**
     * Get all BorrowItems for a specific user.
     */
    @GetMapping("/")
    public List<BorrowItemDTO> getAllBorrowedItemsByUserId() {
        return borrowItemService.getAllBorrowItemsByUserId(userService.getUserIdFromSession());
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
        return borrowItemService.getAllBorrowItemsByRequestId(requestId);
    }

    @GetMapping("/availableitems")
    public List<ItemDTO> getAllAvailableItemsByCollectionId(@RequestParam("collectionId") Integer collectionId) {
        return borrowItemService.getAllAvailableItemsByCollectionId(collectionId);
    }

    @GetMapping("/borrow")
    public List<BorrowItemDTO> borrowItemsByCollectionId(@RequestParam Integer collectionId,
                                                         @RequestParam Integer numberOfItems) {


        return borrowItemService.getBorrowItemsByCollection(collectionId, numberOfItems, userService.getUserIdFromSession());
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

        // Return the updated items if no errors, its transactional so if anything fails all will be restored
        return borrowItemService.updateBorrowedUntilDates(body, userId);
    }


    /**
     * Remove borrowed items
     */
    @DeleteMapping("/")
    @PreAuthorize("hasAuthority('Admin')")
    public void deleteBorrowItem(@RequestParam Integer borrowedItemId) {

        borrowItemService.deleteBorrowItem(borrowedItemId);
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

        List<BorrowItemDTO> returnedItems = new ArrayList<>();

        for (BorrowItemDTO item : items) {
            try {
                returnedItems.add(borrowItemService.returnBorrowItem(user, item.getId()));
            } catch (Exception e) {
                // some error occurred for this specific item
            }
        }

        try {
            // only send the non-null items via email
            List<BorrowItemDTO> nonNullItems = returnedItems.stream().filter(Objects::nonNull).toList();
            emailService.sendReturned(user, nonNullItems);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return returnedItems;
    }

}