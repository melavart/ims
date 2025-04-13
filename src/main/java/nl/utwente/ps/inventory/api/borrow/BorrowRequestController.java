package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowItemRequestException;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowRequestException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowRequest")
public class BorrowRequestController {

    private final BorrowItemService borrowItemService;
    private final BorrowRequestService borrowRequestService;
    private final UserService userService;


    private static final Logger logger = LoggerFactory.getLogger(BorrowRequestController.class);
    private final EmailService emailService;

    @GetMapping({"/", ""})
    List<BorrowRequestDTO> getAllBorrowRequest() {
        // get the current user
        Integer userId = userService.getUserIdFromSession();
        UserDTO user = userService.findUserById(userId);

        if (user.getRole() == Role.GUEST) {
            // return all the pending requests of the guest
            return borrowRequestService.getAllByGuest(user.getId(), nl.utwente.ps.inventory.database.ResponseStatus.PENDING);
        } else {
            // return all the pending requests of the employee
            return borrowRequestService.getAllByEmployee(user.getId(), nl.utwente.ps.inventory.database.ResponseStatus.PENDING);
        }
    }

    /**
     * Get all borrow requests
     * @param status the status the returned requests should have. If null, all requests in the DB are returned.
     * @return the borrow requests of the user
     */
    @GetMapping({"/all"})
    List<BorrowRequestDTO> getAllBorrowRequest(@RequestParam(required = false) nl.utwente.ps.inventory.database.ResponseStatus status) {
        // get the current user
        Integer userId = userService.getUserIdFromSession();
        UserDTO user = userService.findUserById(userId);

        if (user.getRole() == Role.GUEST) {
            // return all the pending requests of the guest
            return borrowRequestService.getAllByGuest(user.getId(), status);
        } else {
            // return all the pending requests of the employee
            return borrowRequestService.getAllByEmployee(user.getId(), status);
        }
    }

    @Transactional
    @PostMapping("/")
    @PreAuthorize("hasAuthority('Guest')")
    public BorrowRequestWithItemsDTO newBorrowRequest(@RequestBody BorrowRequestWithItemsDTO body) {
        Integer userId = userService.getUserIdFromSession();

        BorrowRequestDTO borrowRequest = body.getBorrowRequest();
        List<BorrowItemDTO> borrowItems = body.getBorrowedItems();

        if (borrowItems.isEmpty()) {
            throw new InvalidBorrowRequestException("Borrow Items cannot be empty");
        }

        // Save the borrow request
        BorrowRequestDTO savedBorrowRequest = borrowRequestService.createBorrowRequest(borrowRequest);

        // Save each borrow item
        List<BorrowItemDTO> savedBorrowItems = new ArrayList<>();

        for (int i = 0; i < borrowItems.size(); i++) {
            BorrowItemDTO borrowItem = borrowItems.get(i);
            // make sure id, user and request are set correctly
            borrowItem.setId(null);
            borrowItem.setUserId(userId);
            borrowItem.setRequestId(savedBorrowRequest.getId());

            // try to create the new item, otherwise remove everything we have created
            try {
                BorrowItemDTO savedItem = borrowItemService.createBorrowItem(borrowItem);
                savedBorrowItems.add(savedItem);
            } catch (InvalidBorrowRequestException e) {
                // something went wrong while creating the borrow item
                // remove the created request, this also removes all already linked items
                borrowRequestService.deleteBorrowRequest(savedBorrowRequest.getId());

                // throw an exception which includes the exception and the item index
                throw new InvalidBorrowItemRequestException(i, e);
            }
        }

        // Try sending email
        try {
            emailService.sendBorrowRequested(savedBorrowRequest, body.getBorrowedItems());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        // Return the saved borrow request and its items
        return new BorrowRequestWithItemsDTO(savedBorrowRequest, savedBorrowItems);
    }


    @GetMapping("/{requestId}")
    BorrowRequestDTO getBorrowRequestById(@PathVariable Integer requestId) {
        return borrowRequestService.getBorrowRequestById(requestId);
    }

    @DeleteMapping("/{requestId}")
    @PreAuthorize("hasAuthority('Admin')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBorrowRequest(@PathVariable Integer requestId) {
        borrowRequestService.deleteBorrowRequest(requestId);
    }

    @PostMapping("/{requestId}/approve")
    @PreAuthorize("hasAuthority('Employee')")
    public BorrowRequestDTO approveBorrowRequest(@PathVariable Integer requestId) {
        Integer userId = userService.getUserIdFromSession();
        return borrowRequestService.approveBorrowRequest(requestId, userId);
    }

    @PostMapping("/{requestId}/deny")
    @PreAuthorize("hasAuthority('Employee')")
    public BorrowRequestDTO denyBorrowRequest(@PathVariable Integer requestId) {
        Integer userId = userService.getUserIdFromSession();
        return borrowRequestService.denyBorrowRequest(requestId, userId);
    }

}