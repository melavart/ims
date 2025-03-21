package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.exception.BorrowRequestNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowRequest")
public class BorrowRequestController {

    private final BorrowRequestService borrowRequestService;
    private final UserRepository userService;

    @GetMapping("/")
    List<BorrowRequestDTO> all() {
        return borrowRequestService.getAllBorrowRequests();
    }

    @Transactional
    @PostMapping("/")
    public BorrowRequestDTO newBorrowRequest(@RequestBody BorrowRequestDTO body) {
        User user = userService.findById(body.getUserId())
                .orElseThrow(() -> new UserNotFoundException(body.getUserId()));
        User supervisor = body.getSupervisorId() != null ? userService.findById(body.getSupervisorId())
                .orElse(null) : null;

        BorrowRequestDTO borrowRequest = borrowRequestService.createBorrowRequest(body);
        return borrowRequestService.createBorrowRequest(borrowRequest);
    }

    @GetMapping("/{id}")
    BorrowRequestDTO one(@PathVariable Integer id) {
        return borrowRequestService.getBorrowRequestById(id);
    }

    @DeleteMapping("/{id}")
    void deleteBorrowRequest(@PathVariable Integer id) {
        borrowRequestService.deleteBorrowRequest(id);
    }

    @PutMapping("/{id}")
    BorrowRequestDTO updateBorrowRequest(@PathVariable Integer id, @RequestBody BorrowRequestDTO body) {
        User user = userService.findById(body.getUserId())
                .orElseThrow(() -> new BorrowRequestNotFoundException(body.getUserId()));
        User supervisor = body.getSupervisorId() != null ? userService.findById(body.getSupervisorId())
                .orElse(null) : null;

        BorrowRequestDTO borrowRequest = borrowRequestService.createBorrowRequest(body);
        return borrowRequestService.updateBorrowRequest(id, borrowRequest);
    }
}