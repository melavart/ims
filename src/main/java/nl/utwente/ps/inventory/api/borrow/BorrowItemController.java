package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowException;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowItemRequestException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowedItems")
public class BorrowItemController {

    private final BorrowItemService borrowItemService;
    private final EmailService emailService;
    private final UserService userService;


    private static final Logger logger = LoggerFactory.getLogger(BorrowItemController.class);

    /**
     * Get all BorrowItems for a specific user.
     */
    @GetMapping("/")
    public List<BorrowItemDTO> getAllBorrowedItemsByUserId(@RequestHeader("Authorization") String authorizationHeader) {
        return borrowItemService.getAllBorrowItemsByUserId(userService.getUserIdFromToken(authorizationHeader));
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

    @GetMapping("/availableitems")
    public ResponseEntity<?> getAllAvailableItemsByCollectionId(@RequestParam("collectionId") Integer collectionId) {
        try {
            List<ItemDTO> availableItems = borrowItemService.getAllAvailableItemsByCollectionId(collectionId);

            // If available items are found, return them with 200 OK status
            if (!availableItems.isEmpty()) {
                return ResponseEntity.ok(availableItems);
            } else {
                // If no available items are found, return 404 Not Found
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No available items found in the collection.");
            }
        } catch (IllegalArgumentException e) {
            // Handle invalid collection ID or other errors
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            // Handle any other unexpected errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while retrieving available items.");
        }
    }

    @GetMapping("/borrow")
    public List<BorrowItemDTO> borrowItemsByCollectionId(@RequestHeader("Authorization") String authorizationHeader, @RequestParam Integer collectionId,
                                                         @RequestParam Integer numberOfItems) {


        return borrowItemService.getBorrowItemsByCollection(collectionId, numberOfItems, userService.getUserIdFromToken(authorizationHeader));
    }

    @PostMapping("/")
    public List<BorrowItemDTO> addBorrowItems(@RequestHeader("Authorization") String authorizationHeader, @RequestBody List<BorrowItemDTO> body) {
        Integer userId = userService.getUserIdFromToken(authorizationHeader);
        UserDTO user = userService.findUserById(userId);

        List<BorrowItemDTO> successfullyAddedItems = new ArrayList<>();

        for (int i = 0; i < body.size(); i++) {
            BorrowItemDTO item = body.get(i);
            try {
                item.setUserId(userId);
                BorrowItemDTO createdItem = borrowItemService.createBorrowItem(item);
                successfullyAddedItems.add(createdItem);
            } catch (Exception e) {

                // delete all created items
                for (BorrowItemDTO createdItem : successfullyAddedItems) {
                    borrowItemService.deleteBorrowItem(createdItem.getId());
                }

                // throw an exception
                throw new InvalidBorrowItemRequestException(i, e);
            }
        }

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
    public List<BorrowItemDTO> updateBorrowedUntilDates(@RequestHeader("Authorization") String authorizationHeader, @RequestBody List<BorrowItemDTO> body) {
        if (body.isEmpty()) {
            throw new InvalidBorrowException("List cannot be empty");
        }

        Integer userId = userService.getUserIdFromToken(authorizationHeader);
        UserDTO user = userService.findUserById(userId);

        BorrowItemDTO firstItem = body.getFirst();
        Long borrowDate = firstItem.getBorrowDate();
        Long borrowedUntil = firstItem.getBorrowedUntil();

        // validate the new borrow date
        borrowItemService.validateBorrowedUntilDate(firstItem, user);

        // check if all the other items have the same borrowDate and borrowedUntil
        for (int i = 1; i < body.size(); i++) {
            BorrowItemDTO item = body.get(i);
            if (!item.getBorrowDate().equals(borrowDate) || !item.getBorrowedUntil().equals(borrowedUntil)) {
                throw new InvalidBorrowItemRequestException(i, "BorrowDate and/or BorrowedUntil does not match those of the other items");
            }
        }

        List<BorrowItemDTO> updatedItems = new ArrayList<>();

        for (BorrowItemDTO item : body) {
            item.setUserId(userId);
            BorrowItemDTO updatedItem = borrowItemService.updateBorrowedUntilDate(item.getId(), item.getBorrowedUntil());
            updatedItems.add(updatedItem);
        }

        // Return the updated items if no errors
        return updatedItems;
    }


    /**
     * Remove borrowed items
     */
    @DeleteMapping("/")
    public void deleteBorrowItem(@RequestBody BorrowItemDTO item) {

        borrowItemService.deleteBorrowItem(item.getId());
    }

    /**
     * Return the given items
     */
    @PutMapping("/return")
    public List<BorrowItemDTO> returnItems(@RequestHeader("Authorization") String authorizationHeader, @RequestBody List<BorrowItemDTO> items) {
        if (items.isEmpty()) {
            throw new InvalidBorrowException("List cannot be empty");
        }

        Integer userId = userService.getUserIdFromToken(authorizationHeader);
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