package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.exception.BorrowRequestNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowRequest")
public class BorrowRequestController {

    private final BorrowItemService borrowItemService;
    private final BorrowRequestService borrowRequestService;
    private final UserRepository userService;


    private static final Logger logger = LoggerFactory.getLogger(BorrowRequestController.class);
    private final EmailService emailService;

    @GetMapping("/")
    List<BorrowRequestDTO> getAllBorrowRequest(@RequestParam("userId") Integer userId) {
        return borrowRequestService.getAllBorrowRequestsByUserId(userId);
    }

    @Transactional
    @PostMapping("/")
    public BorrowRequestDTO newBorrowRequest(@RequestBody BorrowRequestWithItemsDTO body) {

        BorrowRequestDTO borrowRequest = body.getBorrowRequest();
        List<BorrowItemDTO> borrowItems = body.getBorrowedItems();

        // Set the status of the borrow request to PENDING
        borrowRequest.setStatus(ResponseStatus.PENDING);

        // Save the borrow request
        BorrowRequestDTO savedBorrowRequest = borrowRequestService.createBorrowRequest(borrowRequest);

        if(savedBorrowRequest != null) {
            // Save each borrow item
            if (borrowItems != null && !borrowItems.isEmpty()) {
                borrowItems.forEach(borrowItem -> {
                    borrowItem.setRequestId(savedBorrowRequest.getId()); // Associate the borrow request ID
                    borrowItemService.createBorrowItem(borrowItem);
                });
            }
        } else {
            throw new IllegalArgumentException("Borrow request could not be created because of an empty borrowedItem List");
        }

        try {
            emailService.sendBorrowRequested(borrowRequest, borrowItems);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return savedBorrowRequest;
    }

    @GetMapping("/request")
    BorrowRequestDTO getBorrowRequestById(@RequestParam("requestId") Integer requestId) {
        return borrowRequestService.getBorrowRequestById(requestId);
    }

    @DeleteMapping("/")
    void deleteBorrowRequest(@RequestParam("requestId") Integer requestId) {
        borrowRequestService.deleteBorrowRequest(requestId);
    }

    @PutMapping("/")
    BorrowRequestDTO updateBorrowRequest(@RequestParam("requestId") Integer requestId, @RequestBody BorrowRequestDTO body) {
        BorrowRequestDTO request =  borrowRequestService.updateBorrowRequest(requestId, body);

        try {
            emailService.sendBorrowRequestStatusChange(request);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return request;
    }
}