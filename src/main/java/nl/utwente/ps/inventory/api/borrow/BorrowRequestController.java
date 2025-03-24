package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.exception.BorrowRequestNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowRequest")
public class BorrowRequestController {

    private final BorrowRequestService borrowRequestService;
    private final UserRepository userService;

    @GetMapping("/")
    List<BorrowRequestDTO> getAllBorrowRequest(@RequestParam("userId") Integer userId) {
//        // Get the authenticated user's userId
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Integer authenticatedUserId = Integer.parseInt(authentication.getName()); // Assuming the username is the userId

        return borrowRequestService.getAllBorrowRequestsByUserId(userId);
    }

    @Transactional
    @PostMapping
    public BorrowRequestDTO newBorrowRequest(@RequestBody BorrowRequestDTO body) {
//        // Get the authenticated user's ID from the SecurityContext
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Integer authenticatedUserId = Integer.parseInt(authentication.getName()); // Assuming the userId is stored as the username
//
//        // Check if the userId in the request body matches the authenticated user's ID
//        if (!body.getUserId().equals(authenticatedUserId)) {
//            throw new SecurityException("Access denied: You can only create requests for your own user ID.");
//        }
        // Retrieve the user and supervisor from the database
        User user = userService.findById(body.getUserId())
                .orElseThrow(() -> new UserNotFoundException(body.getUserId()));
        User supervisor = body.getSupervisorId() != null ? userService.findById(body.getSupervisorId())
                .orElse(null) : null;

        // Create the borrow request
        BorrowRequestDTO borrowRequest = borrowRequestService.createBorrowRequest(body);
        return borrowRequestService.createBorrowRequest(borrowRequest);
    }

    @GetMapping("/request")
    BorrowRequestDTO getBorrowRequestById(@RequestParam("requestId") Integer requestId) {
////        / Get the authenticated user's username (assumed to be the userId)
//            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
////            Integer authenticatedUserId = Integer.parseInt(authentication.getName());
//
////        // Retrieve the BorrowRequest and validate the userId
////        BorrowRequestDTO request = borrowRequestService.getBorrowRequestById(requestId);
////        if (!request.getUserId().equals(authenticatedUserId)) {
////            throw new SecurityException("Access denied: You are not authorized to access this resource.");
////        }
//        return request;
        return borrowRequestService.getBorrowRequestById(requestId);
    }

    @DeleteMapping
    void deleteBorrowRequest(@RequestParam("requestId") Integer requestId) {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Integer authenticatedUserId = Integer.parseInt(authentication.getName());
//
//        // Retrieve the BorrowRequest and validate the userId
//        BorrowRequestDTO request = borrowRequestService.getBorrowRequestById(requestId);
//        if (!request.getUserId().equals(authenticatedUserId)) {
//            throw new SecurityException("Access denied: You are not authorized to access this resource.");
//        }
        borrowRequestService.deleteBorrowRequest(requestId);
    }

    @PutMapping
    BorrowRequestDTO updateBorrowRequest(@RequestParam("requestId") Integer requestId, @RequestBody BorrowRequestDTO body) {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Integer authenticatedUserId = Integer.parseInt(authentication.getName());
//
//        // Retrieve the BorrowRequest and validate the userId
//        BorrowRequestDTO request = borrowRequestService.getBorrowRequestById(requestId);
//        if (!request.getUserId().equals(authenticatedUserId)) {
//            throw new SecurityException("Access denied: You are not authorized to access this resource.");
//        }
//        BorrowRequestDTO borrowRequest = borrowRequestService.createBorrowRequest(body);
        return borrowRequestService.updateBorrowRequest(requestId, body);
    }
}