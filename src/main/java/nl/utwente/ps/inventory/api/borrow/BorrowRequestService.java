package nl.utwente.ps.inventory.api.borrow;

import lombok.RequiredArgsConstructor;
import nl.utwente.ps.inventory.api.exception.BorrowRequestNotFoundException;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowException;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowRequestException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.api.supervisor.SupervisorDTO;
import nl.utwente.ps.inventory.api.supervisor.SupervisorService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.BorrowRequest;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.mappers.BorrowRequestMapper;
import nl.utwente.ps.inventory.mappers.UserMapper;
import nl.utwente.ps.inventory.repository.BorrowRequestRepository;
import nl.utwente.ps.inventory.repository.UserRepository;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowRequestService {

    private final UserService userService;
    private final BorrowItemService borrowItemService;
    private final BorrowRequestRepository repository;
    private final BorrowRequestMapper borrowRequestMapper;
    private final UserRepository userRepository;
    private final SupervisorService supervisorService;
    private final UserMapper userMapper;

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

    /**
     * Get all borrow requests from the given guest with the provided status
     * @param guestId the guest to get the requests from
     * @param status the status the requests should have, if status=null all requests ever created will be returned
     * @return the list of requests of the guest matching the status
     */
    public List<BorrowRequestDTO> getAllByGuest(Integer guestId, ResponseStatus status) {
        // check if the provided user even exists
        userService.findUserById(guestId);

        List<BorrowRequest> requests;
        if (status != null) {
            // get only the requests with the given status
            requests = repository.findAllByGuestIdAndStatus(guestId, status);
            return borrowRequestMapper.borrowRequestToDTOSet(requests);
        }

        // get all requests
        requests = repository.findAllByGuestId(guestId);
        return borrowRequestMapper.borrowRequestToDTOSet(requests);
    }

    /**
     * Get all borrow requests from the given employeeId with the provided status
     * @param employeeId the employeeId to get the requests from
     * @param status the status the requests should have, if status=null all requests ever created will be returned
     * @return the list of requests of the employeeId matching the status
     */
    public List<BorrowRequestDTO> getAllByEmployee(Integer employeeId, ResponseStatus status) {
        // check if the provided user even exists
        userService.findUserById(employeeId);

        List<BorrowRequest> requests;
        if (status != null) {
            // get only the requests with the given status
            requests = repository.findAllByEmployeeIdAndStatus(employeeId, status);
            return borrowRequestMapper.borrowRequestToDTOSet(requests);
        }

        // get all requests
        requests = repository.findAllByEmployeeId(employeeId);
        return borrowRequestMapper.borrowRequestToDTOSet(requests);
    }

    public BorrowRequestDTO getBorrowRequestById(Integer id) {
        BorrowRequest borrowRequest = repository.findById(id)
                .orElseThrow(() -> new BorrowRequestNotFoundException(id));
        return borrowRequestMapper.borrowRequestToBorrowRequestDTO(borrowRequest);
    }

    public BorrowRequestDTO createBorrowRequest(BorrowRequestDTO borrowRequestDTO) {
        // make sure the ID is not set
        borrowRequestDTO.setId(null);
        // its just created, so make sure the status is pending
        borrowRequestDTO.setStatus(ResponseStatus.PENDING);
        // set the request date as the current time
        borrowRequestDTO.setRequestDate(UnixTime.getCurrentTime());

        // validate the guest
        UserDTO guest = userService.findUserById(borrowRequestDTO.getGuestId());
        if (!guest.getRole().equals(Role.GUEST)) {
            throw new InvalidBorrowRequestException("Only guests are allowed to create borrow requests.");
        }

        // validate the employee
        UserDTO employee = userService.findUserById(borrowRequestDTO.getEmployeeId());
        List<SupervisorDTO> supervisors = supervisorService.findSupervisorsByGuest(guest.getId());

        // check if one of the supervisors matches the employee
        if (supervisors.stream().noneMatch(s -> s.getEmployeeId().equals(employee.getId()))) {
            throw new InvalidBorrowRequestException("The employee is not a supervisor of the guest");
        }

        // save and return the request
        BorrowRequest savedBorrowRequest = repository.save(convertDtoToEntity(borrowRequestDTO));
        return borrowRequestMapper.borrowRequestToBorrowRequestDTO(savedBorrowRequest);
    }

    public BorrowRequestDTO denyBorrowRequest(Integer requestId, Integer employeeId) {
        return changeBorrowRequestStatus(requestId, employeeId, ResponseStatus.REJECTED);
    }

    public BorrowRequestDTO approveBorrowRequest(Integer requestId, Integer employeeId) {
        // try to change the status of the borrow request, throws an exception when not possible
        return changeBorrowRequestStatus(requestId, employeeId, ResponseStatus.APPROVED);
        // TODO should we do something with the items associated with the request??
    }

    /**
     * Change the status of a borrow request
     * @param requestId the ID of the borrow request to change
     * @param employeeId the employee who changed the status
     * @param status the new request status
     * @return the updated borrow request
     */
    private BorrowRequestDTO changeBorrowRequestStatus(Integer requestId, Integer employeeId, ResponseStatus status) {

        BorrowRequestDTO request = getBorrowRequestById(requestId);

        if (!request.getEmployeeId().equals(employeeId)) {
            throw new InvalidBorrowException("You cannot change a borrow request status of a request you are not assigned to.");
        }

        try {
            // validate that the user and employee still exist
            userService.findUserById(request.getGuestId());
            userService.findUserById(request.getEmployeeId());
        } catch (Exception e) {
            // guest or employee has been removed but somehow this request is still available
            // remove the request and throw an error
            deleteBorrowRequest(requestId);
            throw new InvalidBorrowRequestException("This borrow request is no longer available: " + e.getMessage());
        }

        // update the request status and set the response date
        request.setStatus(status);
        request.setResponseDate(UnixTime.getCurrentTime());

        // validate response date
        if (request.getRequestDate() > request.getResponseDate()) {
            throw new InvalidBorrowRequestException("It is not possible to respond to a request before it has been requested.");
        }

        // save the request and return the result
        BorrowRequest savedBorrowRequest = repository.save(borrowRequestMapper.borrowRequestDTOToBorrowRequest(request));
        return borrowRequestMapper.borrowRequestToBorrowRequestDTO(savedBorrowRequest);
    }

    /**
     * Delete a borrow request and all its associated items
     * @param id the id of the request to remove
     */
    public void deleteBorrowRequest(Integer id) {
        // validate if the request even exists
        BorrowRequestDTO request = getBorrowRequestById(id);


        // Delete all BorrowItems associated with the given request ID
        borrowItemService.deleteAllByRequestId(request.getId());

        // Delete the BorrowRequest itself
        repository.deleteById(request.getId());
    }
}