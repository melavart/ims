package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.user.UserController;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PostMapping("/")
    public List<BorrowItemDTO> addBorrowItems(@RequestBody List<BorrowItemDTO> body) {
        return body.stream()
                .map(borrowItemService::createBorrowItem)
                .toList();
    }
    // http://localhost:8080/api/borrowedItems/borrow?collectionId=56&numberOfItems=1&userId=4
    @PostMapping("/borrow")
    public List<BorrowItemDTO> borrowItems(@RequestParam Integer collectionId,
                                                           @RequestParam Integer numberOfItems,
                                                           @RequestParam Integer userId) {

        UserDTO user = userService.findUserById(userId);
        List<BorrowItemDTO> borrowedItems = borrowItemService.borrowItemsByCollectionAndQuantity(collectionId, numberOfItems, userId);

        try {
            emailService.sendBorrowed(user, borrowedItems);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return borrowedItems;
    }

    //Get items by colllection id and specific number
    @GetMapping("/borrow")
    public List<BorrowItemDTO> borrowItemsByCollectionId(@RequestParam Integer collectionId,
                                           @RequestParam Integer numberOfItems,
                                           @RequestParam Integer userId) {
        return borrowItemService.getBorrowItemsByCollectionId(collectionId, numberOfItems, userId);
    }

    /**
     * Update a BorrowItem by its ID.
     */
    @PutMapping("/")
    public BorrowItemDTO updateBorrowItem(@RequestParam("borrowedItemId") Integer borrowedItemId, @RequestBody BorrowItemDTO body) {

        return borrowItemService.updateBorrowItem(borrowedItemId, body);
    }

    /**
     * Delete a BorrowItem by its ID.
     */
    @DeleteMapping("/")
    public void deleteBorrowItem(@RequestParam("borrowedItemId") Integer borrowedItemId) {
        borrowItemService.deleteBorrowItem(borrowedItemId);
    }
}