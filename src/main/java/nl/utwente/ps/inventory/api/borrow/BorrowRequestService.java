package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.exception.BorrowRequestNotFoundException;
import nl.utwente.ps.inventory.database.BorrowRequest;
import nl.utwente.ps.inventory.mappers.BorrowRequestMapper;
import nl.utwente.ps.inventory.repository.BorrowRequestRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BorrowRequestService {

    private final BorrowItemService borrowItemService;
    private final BorrowRequestRepository repository;
    private final BorrowRequestMapper borrowRequestMapper;

    public List<BorrowRequestDTO> getAllBorrowRequests() {
        return repository.findAll()
                .stream()
                .map(borrowRequestMapper::borrowRequestToBorrowRequestDTO)
                .collect(Collectors.toList());
    }

    public List<BorrowRequestDTO> getAllBorrowRequestsByUserId(Integer userId) {
        return repository.findAllByUserId(userId)
                .stream()
                .map(borrowRequestMapper::borrowRequestToBorrowRequestDTO)
                .collect(Collectors.toList());
    }

    public BorrowRequestDTO getBorrowRequestById(Integer id) {
        BorrowRequest borrowRequest = repository.findById(id)
                .orElseThrow(() -> new BorrowRequestNotFoundException(id));
        return borrowRequestMapper.borrowRequestToBorrowRequestDTO(borrowRequest);
    }

    public BorrowRequestDTO createBorrowRequest(BorrowRequestDTO borrowRequestDTO) {
        BorrowRequest borrowRequest = borrowRequestMapper.borrowRequestDTOToBorrowRequest(borrowRequestDTO);
        BorrowRequest savedBorrowRequest = repository.save(borrowRequest);
        return borrowRequestMapper.borrowRequestToBorrowRequestDTO(savedBorrowRequest);
    }

    public BorrowRequestDTO updateBorrowRequest(int id, BorrowRequestDTO updatedBorrowRequestDTO) {
        BorrowRequest existingBorrowRequest = repository.findById(id)
                .orElseThrow(() -> new BorrowRequestNotFoundException(id));

        BorrowRequest updatedBorrowRequest = borrowRequestMapper.borrowRequestDTOToBorrowRequest(updatedBorrowRequestDTO);
        existingBorrowRequest.setUser(updatedBorrowRequest.getUser());
        existingBorrowRequest.setSupervisor(updatedBorrowRequest.getSupervisor());
        existingBorrowRequest.setStatus(updatedBorrowRequest.getStatus());
        existingBorrowRequest.setRequestDate(updatedBorrowRequest.getRequestDate());
        existingBorrowRequest.setResponseDate(updatedBorrowRequest.getResponseDate());

        BorrowRequest savedBorrowRequest = repository.save(existingBorrowRequest);
        return borrowRequestMapper.borrowRequestToBorrowRequestDTO(savedBorrowRequest);
    }

    public void deleteBorrowRequest(Integer id) {
        // Delete all BorrowItems associated with the given request ID
        borrowItemService.deleteAllByRequestId(id);

        // Delete the BorrowRequest itself
        repository.deleteById(id);
    }
}