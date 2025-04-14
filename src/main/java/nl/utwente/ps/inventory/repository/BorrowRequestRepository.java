package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.BorrowRequest;
import nl.utwente.ps.inventory.database.ResponseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowRequestRepository extends JpaRepository<BorrowRequest, Integer> {

    // Custom query method to find all borrow requests by user ID
    List<BorrowRequest> findAllByGuestId(Integer guestId);

    List<BorrowRequest> findAllByEmployeeId(Integer employeeId);

    List<BorrowRequest> findAllByGuestIdAndStatus(Integer guestId, ResponseStatus status);

    List<BorrowRequest> findAllByEmployeeIdAndStatus(Integer employeeId, ResponseStatus status);

}