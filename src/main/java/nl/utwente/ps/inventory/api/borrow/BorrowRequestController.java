package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.exception.BorrowRequestNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowRequest")
public class BorrowRequestController {

    private final BorrowItemService borrowItemService;
    private final BorrowRequestService borrowRequestService;
    private final UserService userService;


    private static final Logger logger = LoggerFactory.getLogger(BorrowRequestController.class);
    private final EmailService emailService;

    @GetMapping("/")
    List<BorrowRequestDTO> getAllBorrowRequest(@RequestHeader("Authorization") String authorizationHeader) {
        return borrowRequestService.getAllBorrowRequestsByUserId(userService.getUserIdFromToken(authorizationHeader));
    }

    @Transactional
    @PostMapping("/")
    public ResponseEntity<?> newBorrowRequest(@RequestHeader("Authorization") String authorizationHeader, @RequestBody BorrowRequestWithItemsDTO body) {
        Integer userId = userService.getUserIdFromToken(authorizationHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Authorization header.");
        }
        Set<String> errorMessages = new HashSet<>(); // Use Set to avoid duplicates
        BorrowRequestDTO savedBorrowRequest = null;

        try {
            BorrowRequestDTO borrowRequest = body.getBorrowRequest();
            List<BorrowItemDTO> borrowItems = body.getBorrowedItems();

            // Set the status of the borrow request to PENDING
            borrowRequest.setStatus(ResponseStatus.PENDING);

            // Save the borrow request
            savedBorrowRequest = borrowRequestService.createBorrowRequest(borrowRequest);

            if (savedBorrowRequest != null) {
                // Save each borrow item
                if (borrowItems != null && !borrowItems.isEmpty()) {
                    BorrowRequestDTO finalSavedBorrowRequest = savedBorrowRequest;
                    borrowItems.forEach(borrowItem -> {
                        borrowItem.setUserId(userId);
                        borrowItem.setRequestId(finalSavedBorrowRequest.getId()); // Associate the borrow request ID
                        borrowItemService.createBorrowItem(borrowItem);
                    });
                }
            } else {
                // If no borrow request was saved, add error message
                errorMessages.add("Borrow request could not be created because the borrow item list is empty.");
            }
        } catch (IllegalArgumentException e) {
            // Handle invalid arguments and capture the exception message
            errorMessages.add("Failed to create borrow request: " + e.getMessage());
        } catch (Exception e) {
            // Handle other exceptions
            errorMessages.add("An unexpected error occurred while creating the borrow request: " + e.getMessage());
        }

        // If borrow request creation or item saving failed, return the error messages
        if (!errorMessages.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ArrayList<>(errorMessages));
        }

        // Try sending email (if no errors so far)
        try {
            emailService.sendBorrowRequested(savedBorrowRequest, body.getBorrowedItems());
        } catch (Exception e) {
            logger.error("Failed to send BorrowRequest email: " + e.getMessage(), e);
            errorMessages.add("Failed to send BorrowRequest email: " + e.getMessage());
        }

        // If there were email sending errors, return those messages
        if (!errorMessages.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ArrayList<>(errorMessages));
        }

        // Return the saved borrow request if no errors
        return ResponseEntity.ok(savedBorrowRequest);
    }


    @GetMapping("/request")
    BorrowRequestDTO getBorrowRequestById(@RequestParam("requestId") Integer requestId) {
        return borrowRequestService.getBorrowRequestById(requestId);
    }

    @DeleteMapping("/")
    public ResponseEntity<?> deleteBorrowRequest(@RequestParam("requestId") Integer requestId) {
        Set<String> errorMessages = new HashSet<>(); // Use Set to avoid duplicates

        try {
            borrowRequestService.deleteBorrowRequest(requestId);
        } catch (IllegalArgumentException e) {
            // Capture the specific exception message
            String errorMessage = "Failed to delete BorrowRequest with ID " + requestId + ": " + e.getMessage();
            errorMessages.add(errorMessage);
        } catch (Exception e) {
            // Capture other exceptions
            String errorMessage = "Failed to delete BorrowRequest with ID " + requestId + ": " + e.getMessage();
            errorMessages.add(errorMessage);
        }

        // If errors were encountered, return the error messages
        if (!errorMessages.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ArrayList<>(errorMessages));
        }

        // Return a success message if no errors
        return ResponseEntity.ok("Successfully deleted BorrowRequest with ID " + requestId);
    }


    @PutMapping("/")
    public ResponseEntity<?> updateBorrowRequest(@RequestHeader("Authorization") String authorizationHeader, @RequestParam("requestId") Integer requestId, @RequestBody BorrowRequestDTO body) {
        Integer userId = userService.getUserIdFromToken(authorizationHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Authorization header.");
        }
        Set<String> errorMessages = new HashSet<>(); // Use Set to avoid duplicates
        BorrowRequestDTO request = null;

        try {
            request = borrowRequestService.updateBorrowRequest(requestId, body);
        } catch (IllegalArgumentException e) {
            // Capture the specific exception message
            String errorMessage = "Failed to update BorrowRequest with ID " + requestId + ": " + e.getMessage();
            errorMessages.add(errorMessage);
        } catch (Exception e) {
            // Capture other exceptions
            String errorMessage = "Failed to update BorrowRequest with ID " + requestId + ": " + e.getMessage();
            errorMessages.add(errorMessage);
        }

        // Try sending email (if no errors so far)
        if (request != null) {
            try {
                emailService.sendBorrowRequestStatusChange(request);
            } catch (Exception e) {
                logger.error("Failed to send BorrowRequest status change email: " + e.getMessage(), e);
                errorMessages.add("Failed to send BorrowRequest status change email: " + e.getMessage());
            }
        }

        // If errors were encountered, return the error messages
        if (!errorMessages.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ArrayList<>(errorMessages));
        }

        // Return the updated request if no errors
        return ResponseEntity.ok(request);
    }

}