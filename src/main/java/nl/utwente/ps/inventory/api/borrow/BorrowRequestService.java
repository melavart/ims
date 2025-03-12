package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.exception.BorrowRequestNotFoundException;
import nl.utwente.ps.inventory.database.BorrowRequest;
import nl.utwente.ps.inventory.repository.BorrowItemRepository;
import nl.utwente.ps.inventory.repository.BorrowRequestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowRequestService {

    private final BorrowRequestRepository repository;

    public List<BorrowRequest> getAllBorrowRequests() {
        return repository.findAll();
    }

    public BorrowRequest getBorrowRequestById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new BorrowRequestNotFoundException(id));
    }

    public BorrowRequest createBorrowRequest(BorrowRequest borrowRequest) {
        return repository.save(borrowRequest);
    }

    public BorrowRequest updateBorrowRequest(int id, BorrowRequest updatedBorrowRequest) {
        BorrowRequest borrowRequest = repository.findById(id)
                .orElseThrow(() -> new BorrowRequestNotFoundException(id));

        borrowRequest.setUser(updatedBorrowRequest.getUser());
        borrowRequest.setSupervisor(updatedBorrowRequest.getSupervisor());
        borrowRequest.setStatus(updatedBorrowRequest.getStatus());
        borrowRequest.setRequestDate(updatedBorrowRequest.getRequestDate());
        borrowRequest.setResponseDate(updatedBorrowRequest.getResponseDate());

        return repository.save(borrowRequest);
    }

    public void deleteBorrowRequest(Integer id) {
        repository.deleteById(id);
    }
}
