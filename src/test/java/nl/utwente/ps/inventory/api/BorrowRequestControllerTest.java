package nl.utwente.ps.inventory.api;

import nl.utwente.ps.inventory.api.borrow.*;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.exception.InvalidBorrowRequestException;
import nl.utwente.ps.inventory.api.supervisor.SupervisorService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.database.BorrowRequest;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.utils.ApiUtils;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class BorrowRequestControllerTest {


    @Autowired
    private ApiUtils apiUtils;
    @Autowired
    private BorrowRequestService borrowRequestService;
    @Autowired
    private SupervisorService supervisorService;
    @Autowired
    private BorrowItemService borrowItemService;

    @Test
    void testBorrowRequestService() {

        UserDTO employee = apiUtils.createUser(Role.ADMIN);
        UserDTO guest = apiUtils.createUser(Role.GUEST);

        ApiUtils.InitializedItemCollection objects = apiUtils.initializeItemCollection();
        BorrowRequestWithItemsDTO requestWithItems = getBorrowRequestWithItemsDTO(objects, guest, employee);

        // employee is not a supervisor of the guest
        assertThrows(InvalidBorrowRequestException.class, () -> {
            borrowRequestService.createBorrowRequestWithItems(guest.getId(), requestWithItems);
        });

        // create the supervisor link
        supervisorService.createSupervisor(guest.getId(), employee.getId(), true);

        // try again, this time it SHOULD work
        BorrowRequestWithItemsDTO result = borrowRequestService.createBorrowRequestWithItems(guest.getId(), requestWithItems);
        Integer requestId = result.getBorrowRequest().getId();

        // validate the result
        assertEquals(guest.getId(), result.getBorrowRequest().getGuestId());
        assertEquals(employee.getId(), result.getBorrowRequest().getEmployeeId());
        assertEquals(1, result.getBorrowedItems().size());
        assertEquals(requestWithItems.getBorrowedItems().getFirst().getUserId(), result.getBorrowedItems().getFirst().getUserId());

        // validate result with getter functions
        assertEquals(result.getBorrowRequest(), borrowRequestService.getBorrowRequestById(requestId));
        assertEquals(result.getBorrowedItems(), borrowRequestService.getAllBorrowItemsByRequestId(requestId));
        assertEquals(result.getBorrowedItems(), borrowRequestService.getAllNonReturnedBorrowItemsByRequestId(requestId));
        assertIterableEquals(List.of(result.getBorrowRequest()), borrowRequestService.getAllByEmployee(employee.getId(), ResponseStatus.PENDING));
        assertIterableEquals(List.of(result.getBorrowRequest()), borrowRequestService.getAllByGuest(guest.getId(), ResponseStatus.PENDING));

        // try to approve as guest
        assertThrows(InvalidBorrowRequestException.class, () -> {
            borrowRequestService.approveBorrowRequest(requestId, guest.getId());
        });
        assertThrows(InvalidBorrowRequestException.class, () -> {
            borrowRequestService.denyBorrowRequest(requestId, guest.getId());
        });
        assertEquals(ResponseStatus.PENDING, result.getBorrowRequest().getStatus());

        // approve as employee, and store the updated request
        BorrowRequestDTO updatedRequest = borrowRequestService.approveBorrowRequest(requestId, employee.getId());

        // try to deny after approving
        assertThrows(InvalidBorrowRequestException.class, () -> {
            borrowRequestService.denyBorrowRequest(requestId, employee.getId());
        });

        // check if request was correctly updated
        assertEquals(ResponseStatus.APPROVED ,updatedRequest.getStatus());
        assertIterableEquals(List.of(updatedRequest), borrowRequestService.getAllByEmployee(employee.getId(), ResponseStatus.APPROVED));
        assertIterableEquals(List.of(updatedRequest), borrowRequestService.getAllByGuest(guest.getId(), ResponseStatus.APPROVED));

        // return the item
        List<BorrowItemDTO> returnedItems = borrowItemService.returnBorrowedItems(guest.getId(), result.getBorrowedItems());
        assertEquals(1, returnedItems.size());

        // update return date, everything else should be the same
        BorrowItemDTO item = result.getBorrowedItems().getFirst();
        item.setReturnDate(returnedItems.getFirst().getReturnDate());
        assertEquals(item, returnedItems.getFirst());

        assertEquals(List.of(item), borrowRequestService.getAllBorrowItemsByRequestId(requestId));
        assertEquals(List.of(), borrowRequestService.getAllNonReturnedBorrowItemsByRequestId(requestId));

    }

    private static @NotNull BorrowRequestWithItemsDTO getBorrowRequestWithItemsDTO(ApiUtils.InitializedItemCollection objects, UserDTO guest, UserDTO employee) {
        CollectionDTO collection = objects.itemCollection();

        Long now = UnixTime.getCurrentTime();
        Long borrowedUntil = now + UnixTime.MONTH;

        BorrowItemDTO borrowItemDTO = new BorrowItemDTO(null, guest.getId(), collection.getId(), null, null, null, collection.getAvailableQuantity(), null, borrowedUntil, null);
        BorrowRequestDTO request = new BorrowRequestDTO(null, guest.getId(), employee.getId(), null, now, null);

        return new BorrowRequestWithItemsDTO(request, List.of(borrowItemDTO));
    }

}
