package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.database.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowItemRepository extends JpaRepository<BorrowItem, Integer> {
    List<BorrowItem> findAllByRequestId(Integer request_id);
    List<BorrowItem> findAllByUserId(Integer user_id);
    BorrowItem findBorrowItemByItemId(Integer item_id);
    /**
     * Get a list of all users who have borrowed items
     * @return the list of all users which have a borrow item where the returnDate is null
     */
    @Query(value = "select distinct i.user from BorrowItem i where i.returnDate is null")
    List<User> findAllUsersWithBorrowedItems();

    /**
     * Get all items a user has currently borrowed
     * @param userId the user
     * @return all borrow items of the user where returnDate is null
     */
    @Query(value = "select distinct i from BorrowItem i where i.user.id = :userId and i.returnDate is null")
    List<BorrowItem> findAllBorrowedItemsByUser(Integer userId);

    /**
     * Deletes all items associated with a specific request ID.
     *
     * @param request_id the ID of the request
     */
    void deleteAllByRequestId(Integer request_id);
}
