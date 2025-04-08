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
import nl.utwente.ps.inventory.utils.UnixTime;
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
        User user = userRepository.findById(borrowRequestDTO.getGuestId()).orElse(null);
        if(user == null) {
            throw new UserNotFoundException(borrowRequestDTO.getGuestId());
        }
        borrowRequest.setGuest(user);
        User supervisor = userRepository.findById(borrowRequestDTO.getEmployeeId()).orElse(null);
        if(supervisor == null) {
            throw new UserNotFoundException(borrowRequestDTO.getGuestId());
        }else if(supervisor.getRole() == Role.GUEST) {
            throw new IllegalArgumentException("Supervisor must have the role 'employee' or 'admin'.");
        }
        borrowRequest.setEmployee(supervisor);

        return borrowRequest;
    }
    public List<BorrowRequestDTO> getAllBorrowRequests() {
        return repository.findAll()
                .stream()
                .map(borrowRequestMapper::borrowRequestToBorrowRequestDTO)
                .collect(Collectors.toList());
    }

    public List<BorrowRequestDTO> getAllBorrowRequestsByUserId(Integer userId) {
        return repository.findAllByGuestId(userId)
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
        System.out.println("U: " + borrowRequestDTO.getGuestId() + " S: " + borrowRequestDTO.getEmployeeId());

        // Validate that the supervisorId belongs to a user with the role 'admin'
        UserDTO supervisor= userService.findUserById(borrowRequestDTO.getEmployeeId());
        if (supervisor != null && (supervisor.getRole() == Role.GUEST)) {
            throw new IllegalArgumentException("Supervisor must have the role 'employee' or 'admin'.");
        }
        borrowRequestDTO.setRequestDate(UnixTime.getCurrentTime());

        BorrowRequest savedBorrowRequest = repository.save(convertDtoToEntity(borrowRequestDTO));
        return borrowRequestMapper.borrowRequestToBorrowRequestDTO(savedBorrowRequest);
    }

    public BorrowRequestDTO updateBorrowRequest(int id, BorrowRequestDTO updatedBorrowRequestDTO) {
        BorrowRequest existingBorrowRequest = repository.findById(id)
                .orElseThrow(() -> new BorrowRequestNotFoundException(id));

        BorrowRequest updatedBorrowRequest = borrowRequestMapper.borrowRequestDTOToBorrowRequest(updatedBorrowRequestDTO);
        existingBorrowRequest.setGuest(updatedBorrowRequest.getGuest());
        existingBorrowRequest.setEmployee(updatedBorrowRequest.getEmployee());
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