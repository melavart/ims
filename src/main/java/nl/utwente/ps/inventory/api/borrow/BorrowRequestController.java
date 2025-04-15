package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowRequest")
public class BorrowRequestController {

    private static final Logger logger = LoggerFactory.getLogger(BorrowRequestController.class);
    private final BorrowRequestService borrowRequestService;
    private final UserService userService;
    private final EmailService emailService;

    @GetMapping({"/", ""})
    List<BorrowRequestDTO> getAllBorrowRequest() {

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

    @GetMapping("/findByUser")
    @PreAuthorize("hasAuthority('Admin')")
    public List<BorrowRequestDTO> findBorrowRequestsByUserId(@RequestParam Integer userId, @RequestParam(required = false) nl.utwente.ps.inventory.database.ResponseStatus status) {
        // Optional: Validate user exists
        UserDTO user = userService.findUserById(userId);

        if (user.getRole() == Role.GUEST) {
            // return all the pending requests of the guest
            return borrowRequestService.getAllByGuest(user.getId(), status);
        } else {
            // return all the pending requests of the employee
            return borrowRequestService.getAllByEmployee(user.getId(), status);
        }
    }

    /**
     * Get all borrow requests
     *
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

        // Save the body with transactional method
        BorrowRequestWithItemsDTO savedBorrowRequest = borrowRequestService.createBorrowRequestWithItems(userId, body);

        // Try sending email
        try {
            emailService.sendBorrowRequested(savedBorrowRequest);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        // Return the saved borrow request and its items
        return savedBorrowRequest;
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
        BorrowRequestDTO borrowRequest = borrowRequestService.approveBorrowRequest(requestId, userId);

        try {
            emailService.sendBorrowRequestStatusChange(borrowRequest);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return borrowRequest;
    }

    @PostMapping("/{requestId}/deny")
    @PreAuthorize("hasAuthority('Employee')")
    public BorrowRequestDTO denyBorrowRequest(@PathVariable Integer requestId) {
        Integer userId = userService.getUserIdFromSession();
        BorrowRequestDTO borrowRequest = borrowRequestService.denyBorrowRequest(requestId, userId);

        try {
            emailService.sendBorrowRequestStatusChange(borrowRequest);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return borrowRequest;
    }

}