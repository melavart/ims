package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.database.BorrowItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowItemRepository extends JpaRepository<BorrowItem, Integer> {
    List<BorrowItem> findAllByRequestId(Integer request_id);
    List<BorrowItem> findAllByUserId(Integer user_id);
    BorrowItem findBorrowItemByItemId(Integer item_id);
    /**
     * Deletes all items associated with a specific request ID.
     *
     * @param request_id the ID of the request
     */
    void deleteAllByRequestId(Integer request_id);
}
