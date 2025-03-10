package nl.utwente.ps.inventory.api.borrow;

import nl.utwente.ps.inventory.api.exception.*;
import nl.utwente.ps.inventory.database.BorrowRequest;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.repository.BorrowRequestRepository;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrowRequest")
public class BorrowRequestController {

    private final BorrowRequestRepository borrowRequestRepository;
    private final UserRepository userRepository;

    BorrowRequestController(BorrowRequestRepository borrowRequestRepository, UserRepository userRepository) {
        this.borrowRequestRepository = borrowRequestRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    List<BorrowRequest> all() {
        return borrowRequestRepository.findAll();
    }

    @Transactional
    @PostMapping("/")
    public BorrowRequest newBorrowRequest(@RequestBody BorrowRequestDTO body) {
        User user = userRepository.findById(body.getUserId())
                .orElseThrow(() -> new UserNotFoundException(body.getUserId()));
        User supervisor = body.getSupervisorId() != null ? userRepository.findById(body.getSupervisorId())
                .orElse(null) : null;

        BorrowRequest borrowRequest = body.createBorrowRequest(user, supervisor);
        return borrowRequestRepository.save(borrowRequest);
    }

    @GetMapping("/{id}")
    BorrowRequest one(@PathVariable Integer id) {
        return borrowRequestRepository.findById(id)
                .orElseThrow(() -> new BorrowRequestNotFoundException(id));
    }

    @DeleteMapping("/{id}")
    void deleteBorrowRequest(@PathVariable Integer id) {
        borrowRequestRepository.deleteById(id);
    }

    @PutMapping("/{id}")
    BorrowRequest updateBorrowRequest(@PathVariable Integer id, @RequestBody BorrowRequestDTO body) {
        BorrowRequest borrowRequest = borrowRequestRepository.findById(id)
                .orElseThrow(() -> new BorrowRequestNotFoundException(id));

        User user = userRepository.findById(body.getUserId())
                .orElseThrow(() -> new BorrowRequestNotFoundException(body.getUserId()));
        User supervisor = body.getSupervisorId() != null ? userRepository.findById(body.getSupervisorId())
                .orElse(null) : null;

        borrowRequest.setUser(user);
        borrowRequest.setSupervisor(supervisor);
        borrowRequest.setStatus(body.getStatus());
        borrowRequest.setRequestDate(body.getRequestDate());
        borrowRequest.setResponseDate(body.getResponseDate());

        return borrowRequestRepository.save(borrowRequest);
    }
}