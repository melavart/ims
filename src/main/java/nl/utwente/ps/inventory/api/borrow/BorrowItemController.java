package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.user.UserController;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        return borrowItemService.getBorrowItemsByCollectionId(collectionId, numberOfItems, userService.getUserIdFromToken(authorizationHeader));
    }

    @PostMapping("/")
    public ResponseEntity<?> addBorrowItems(@RequestHeader("Authorization") String authorizationHeader,@RequestBody List<BorrowItemDTO> body) {
        Integer userId = userService.getUserIdFromToken(authorizationHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Authorization header.");
        }
        List<BorrowItemDTO> successfullyAddedItems = new ArrayList<>();
        Set<String> errorMessages = new HashSet<>(); // Use Set to avoid duplicates

        for (BorrowItemDTO item : body) {
            try {
                item.setUserId(userId);
                BorrowItemDTO createdItem = borrowItemService.createBorrowItem(item);
                successfullyAddedItems.add(createdItem);
            } catch (IllegalArgumentException e) {
                // Capture the specific exception message
                String errorMessage = "Failed to add item with ID " + item.getItemId() + ": " + e.getMessage();
                errorMessages.add(errorMessage);  // Adding to Set ensures no duplicates
            }
        }

        if (errorMessages.isEmpty()) {
            // All items were added successfully
            return ResponseEntity.ok(successfullyAddedItems);
        } else {
            // Some items failed to be added
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(new ArrayList<>(errorMessages)); // Convert Set to List
        }
    }

    // http://localhost:8080/api/borrowedItems/borrow?collectionId=56&numberOfItems=1&userId=4
//    @PostMapping("/borrow")
//    public ResponseEntity<?> borrowItems(@RequestHeader("Authorization") String authorizationHeader, @RequestParam Integer collectionId,
//                                         @RequestParam Integer numberOfItems
//    ) {
//        Integer userId = userService.getUserIdFromToken(authorizationHeader);
//        if (userId == null) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Authorization header.");
//        }
//        UserDTO user = userService.findUserById(userId);
//        Set<String> errorMessages = new HashSet<>();  // Use Set to avoid duplicates
//
//        List<BorrowItemDTO> borrowedItems = new ArrayList<>();
//
//        try {
//            borrowedItems = borrowItemService.borrowItemsByCollectionAndQuantity(collectionId, numberOfItems, userId);
//        } catch (IllegalArgumentException e) {
//            // Capture the specific exception message and avoid duplicates
//            String errorMessage = "Failed to borrow items: " + e.getMessage();
//            errorMessages.add(errorMessage);
//        }
//
//        // If there were errors, return a 400 BAD REQUEST with the error messages
//        if (!errorMessages.isEmpty()) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ArrayList<>(errorMessages));
//        }
//
//        // Try sending email (if no errors so far)
//        try {
//            emailService.sendBorrowed(user, borrowedItems);
//        } catch (Exception e) {
//            logger.error("Failed to send borrowed email: " + e.getMessage(), e);
//            errorMessages.add("Failed to send borrowed email: " + e.getMessage());
//        }
//
//        // If errors were encountered, return the error messages
//        if (!errorMessages.isEmpty()) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ArrayList<>(errorMessages));
//        }
//
//        // Return the borrowed items if no errors
//        return ResponseEntity.ok(borrowedItems);
//    }


    //Get items by colllection id and specific number


    /**
     * Update a BorrowItem by its ID.
     */
    @PutMapping("/")
    public ResponseEntity<?> updateBorrowItems(@RequestHeader("Authorization") String authorizationHeader, @RequestBody List<BorrowItemDTO> body) {
        Integer userId = userService.getUserIdFromToken(authorizationHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Authorization header.");
        }
        Set<String> errorMessages = new HashSet<>(); // Use Set to avoid duplicates
        List<BorrowItemDTO> updatedItems = new ArrayList<>();

        for (BorrowItemDTO item : body) {
            try {
                item.setUserId(userId);
                BorrowItemDTO updatedItem = borrowItemService.updateBorrowItem(item);
                updatedItems.add(updatedItem);
            } catch (IllegalArgumentException e) {
                // Capture specific exception message and avoid duplicates
                String errorMessage = "Failed to update BorrowItem with ID " + item.getId() + ": " + e.getMessage();
                errorMessages.add(errorMessage);
            } catch (Exception e) {
                // Capture other exceptions
                String errorMessage = "Failed to update BorrowItem with ID " + item.getId() + ": " + e.getMessage();
                errorMessages.add(errorMessage);
            }
        }

        // If errors were encountered, return the error messages
        if (!errorMessages.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ArrayList<>(errorMessages));
        }

        // Return the updated items if no errors
        return ResponseEntity.ok(updatedItems);
    }


    /**
     * Delete a BorrowItem by its ID.
     */
    @DeleteMapping("/")
    public ResponseEntity<?> deleteBorrowItem(@RequestParam("borrowedItemId") Integer borrowedItemId) {
        Set<String> errorMessages = new HashSet<>(); // Use Set to avoid duplicates

        try {
            borrowItemService.deleteBorrowItem(borrowedItemId);
        } catch (IllegalArgumentException e) {
            // Capture the specific exception message
            String errorMessage = "Failed to delete BorrowItem with ID " + borrowedItemId + ": " + e.getMessage();
            errorMessages.add(errorMessage);
        } catch (Exception e) {
            // Capture other exceptions
            String errorMessage = "Failed to delete BorrowItem with ID " + borrowedItemId + ": " + e.getMessage();
            errorMessages.add(errorMessage);
        }

        // If errors were encountered, return the error messages
        if (!errorMessages.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ArrayList<>(errorMessages));
        }

        // Return a success message if no errors
        return ResponseEntity.ok("Successfully deleted BorrowItem with ID " + borrowedItemId);
    }

}