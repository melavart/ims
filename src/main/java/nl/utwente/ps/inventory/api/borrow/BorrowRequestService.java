package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.exception.BorrowRequestNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.BorrowRequest;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.mappers.BorrowRequestMapper;
import nl.utwente.ps.inventory.mappers.UserMapperImpl;
import nl.utwente.ps.inventory.repository.BorrowRequestRepository;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BorrowRequestService {

    private final UserService userService;
    private final BorrowItemService borrowItemService;
    private final BorrowRequestRepository repository;
    private final BorrowRequestMapper borrowRequestMapper;
    private final UserMapperImpl userMapperImpl;
    private final UserRepository userRepository;

    public BorrowRequest convertDtoToEntity(BorrowRequestDTO borrowRequestDTO){
        BorrowRequest borrowRequest = borrowRequestMapper.borrowRequestDTOToBorrowRequest(borrowRequestDTO);
        User user = userRepository.findById(borrowRequestDTO.getUserId()).orElse(null);
        if(user == null) {
            throw new UserNotFoundException(borrowRequestDTO.getUserId());
        }
        borrowRequest.setUser(user);
        User supervisor = userRepository.findById(borrowRequestDTO.getSupervisorId()).orElse(null);
        if(supervisor == null) {
            throw new UserNotFoundException(borrowRequestDTO.getUserId());
        }else if(supervisor.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Supervisor must have the role 'admin'.");
        }
        borrowRequest.setSupervisor(supervisor);

        return borrowRequest;
    }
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
        // Validate that the supervisorId belongs to a user with the role 'admin'
        UserDTO supervisor= userService.findUserById(borrowRequestDTO.getSupervisorId());
        if (supervisor != null && (supervisor.getRole() != Role.ADMIN)) {
            throw new IllegalArgumentException("Supervisor must have the role 'admin'.");
        }

        BorrowRequest savedBorrowRequest = repository.save(convertDtoToEntity(borrowRequestDTO));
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