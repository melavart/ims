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
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.mappers.BorrowRequestMapper;
import nl.utwente.ps.inventory.mappers.UserMapper;
import nl.utwente.ps.inventory.repository.BorrowItemRepository;
import nl.utwente.ps.inventory.repository.BorrowRequestRepository;
import nl.utwente.ps.inventory.repository.UserRepository;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowRequestService {

    private final UserService userService;
    private final BorrowItemService borrowItemService;
    private final BorrowRequestRepository borrowRequestRepository;
    private final BorrowRequestMapper borrowRequestMapper;
    private final UserRepository userRepository;
    private final SupervisorService supervisorService;
    private final BorrowItemMapper borrowItemMapper;
    private final BorrowItemRepository borrowItemRepository;

    public BorrowRequest convertDtoToEntity(BorrowRequestDTO borrowRequestDTO) {
        BorrowRequest borrowRequest = borrowRequestMapper.toEntity(borrowRequestDTO);
        User user = userRepository.findById(borrowRequestDTO.getGuestId()).orElse(null);
        if (user == null) {
            throw new UserNotFoundException(borrowRequestDTO.getGuestId());
        }
        borrowRequest.setGuest(user);
        User supervisor = userRepository.findById(borrowRequestDTO.getEmployeeId()).orElse(null);
        if (supervisor == null) {
            throw new UserNotFoundException(borrowRequestDTO.getGuestId());
        } else if (supervisor.getRole() == Role.GUEST) {
            throw new IllegalArgumentException("Supervisor must have the role 'employee' or 'admin'.");
        }
        borrowRequest.setEmployee(supervisor);

        return borrowRequest;
    }

    /**
     * Get all borrow requests from the given guest with the provided status
     *
     * @param guestId the guest to get the requests from
     * @param status  the status the requests should have, if status=null all requests ever created will be returned
     * @return the list of requests of the guest matching the status
     */
    @Transactional
    public List<BorrowRequestDTO> getAllByGuest(Integer guestId, ResponseStatus status) {
        // check if the provided user even exists
        userService.findUserById(guestId);

        List<BorrowRequest> requests;
        if (status != null) {
            // get only the requests with the given status
            requests = borrowRequestRepository.findAllByGuestIdAndStatus(guestId, status);
            return borrowRequestMapper.toDTOList(requests);
        }

        // get all requests
        requests = borrowRequestRepository.findAllByGuestId(guestId);
        return borrowRequestMapper.toDTOList(requests);
    }

    /**
     * Get all borrow requests from the given employeeId with the provided status
     *
     * @param employeeId the employeeId to get the requests from
     * @param status     the status the requests should have, if status=null all requests ever created will be returned
     * @return the list of requests of the employeeId matching the status
     */
    @Transactional
    public List<BorrowRequestDTO> getAllByEmployee(Integer employeeId, ResponseStatus status) {
        // check if the provided user even exists
        userService.findUserById(employeeId);

        List<BorrowRequest> requests;
        if (status != null) {
            // get only the requests with the given status
            requests = borrowRequestRepository.findAllByEmployeeIdAndStatus(employeeId, status);
            return borrowRequestMapper.toDTOList(requests);
        }

        // get all requests
        requests = borrowRequestRepository.findAllByEmployeeId(employeeId);
        return borrowRequestMapper.toDTOList(requests);
    }

    public BorrowRequestDTO getBorrowRequestById(Integer id) {
        BorrowRequest borrowRequest = borrowRequestRepository.findById(id)
                .orElseThrow(() -> new BorrowRequestNotFoundException(id));
        return borrowRequestMapper.toDTO(borrowRequest);
    }

    @Transactional
    public BorrowRequestWithItemsDTO createBorrowRequestWithItems(Integer userId, BorrowRequestWithItemsDTO request) {
        UserDTO user = userService.findUserById(userId);

        // make sure the guest is set correctly
        BorrowRequestDTO borrowRequest = request.getBorrowRequest();
        borrowRequest.setGuestId(user.getId());

        // create the request
        borrowRequest = createBorrowRequest(borrowRequest);

        // add all items
        List<BorrowItemDTO> borrowItems = request.getBorrowedItems();
        List<BorrowItemDTO> savedBorrowItems = borrowItemService.createBorrowItemsWithRequest(user.getId(), borrowItems, borrowRequest);

        // return the result
        return new BorrowRequestWithItemsDTO(borrowRequest, savedBorrowItems);
    }

    private BorrowRequestDTO createBorrowRequest(BorrowRequestDTO borrowRequestDTO) {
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
        BorrowRequest savedBorrowRequest = borrowRequestRepository.save(borrowRequestMapper.toEntity(borrowRequestDTO));
        return borrowRequestMapper.toDTO(savedBorrowRequest);
    }

    @Transactional
    public BorrowRequestDTO denyBorrowRequest(Integer requestId, Integer employeeId) {
        BorrowRequestDTO request =  changeBorrowRequestStatus(requestId, employeeId, ResponseStatus.REJECTED);

        // only get the non returned items
        List<BorrowItemDTO> borrowedItems = getAllNonReturnedBorrowItemsByRequestId(requestId);
        borrowItemService.returnBorrowedItems(employeeId, borrowedItems);

        return request;
    }

    @Transactional
    public BorrowRequestDTO approveBorrowRequest(Integer requestId, Integer employeeId) {
        // try to change the status of the borrow request, throws an exception when not possible
        return changeBorrowRequestStatus(requestId, employeeId, ResponseStatus.APPROVED);
    }

    /**
     * Change the status of a borrow request
     *
     * @param requestId  the ID of the borrow request to change
     * @param employeeId the employee who changed the status
     * @param status     the new request status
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
            deleteBorrowRequestInternal(request);
            throw new InvalidBorrowRequestException("This borrow request is no longer available: " + e.getMessage());
        }

        // update the request status and set the response date
        request.setStatus(status);
        request.setResponseDate(UnixTime.getCurrentTime());

        // validate response date
        if (request.getRequestDate() > request.getResponseDate()) {
            throw new InvalidBorrowRequestException("It is not possible to respond to a request before the request date.");
        }

        // save the request and return the result
        BorrowRequest savedBorrowRequest = borrowRequestRepository.save(borrowRequestMapper.toEntity(request));
        return borrowRequestMapper.toDTO(savedBorrowRequest);
    }

    /**
     * Delete a borrow request and all its associated items
     *
     * @param id the id of the request to remove
     */
    @Transactional
    public void deleteBorrowRequest(Integer id) {
        // validate if the request even exists
        BorrowRequestDTO request = getBorrowRequestById(id);
        deleteBorrowRequestInternal(request);
    }

    /**
     * Non-transactional method to delete a borrow request
     *
     * @param request the request to delete
     */
    private void deleteBorrowRequestInternal(BorrowRequestDTO request) {
        // Delete all BorrowItems associated with the given request ID
        deleteBorrowItemsByRequest(request);

        // Delete the BorrowRequest itself
        borrowRequestRepository.deleteById(request.getId());
    }

    /**
     * Get a list of all the requested items
     * @param requestId the request
     * @return the list of requested items
     */
    public List<BorrowItemDTO> getAllBorrowItemsByRequestId(Integer requestId) {
        BorrowRequestDTO request = getBorrowRequestById(requestId);
        return borrowItemMapper.toDTOList(borrowItemRepository.findAllByRequestId(request.getId()));
    }

    /**
     * Get all not yet returned items linked to a request
     * @param requestId the request
     * @return the non returned items
     */
    public List<BorrowItemDTO> getAllNonReturnedBorrowItemsByRequestId(Integer requestId) {
        BorrowRequestDTO request = getBorrowRequestById(requestId);
        return borrowItemMapper.toDTOList(borrowItemRepository.findAllByRequestIdAndReturnDateIsNull(request.getId()));
    }

    private void deleteBorrowItemsByRequest(BorrowRequestDTO request) {
        List<BorrowItemDTO> borrowItems = getAllBorrowItemsByRequestId(request.getId());
        for (BorrowItemDTO borrowItem : borrowItems) {
            borrowItemService.deleteBorrowItem(borrowItem.getId());
        }
    }

    @Transactional
    public void deleteAll() {
        borrowRequestRepository.deleteAll();
    }
}