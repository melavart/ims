package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowItemRepository extends JpaRepository<BorrowItem, Integer> {
    List<BorrowItem> findAllByRequestId(Integer requestId);

    /**
     * Get all non returned borrow items a request
     *
     * @param requestId the request
     * @return the not returned items
     */
    List<BorrowItem> findAllByRequestIdAndReturnDateIsNull(Integer requestId);

    List<BorrowItem> findAllByUserId(Integer userId);

    BorrowItem findBorrowItemByItemId(Integer itemId);

    List<BorrowItem> findAllByItemCollectionIdAndItemIdOrderByIdDesc(Integer collectionId, Integer itemId);

    /**
     * Get a list of all users who have borrowed items
     *
     * @return the list of all users which have a borrow item where the returnDate is null
     */
    @Query(value = "select distinct i.user from BorrowItem i where i.returnDate is null")
    List<User> findAllUsersWithBorrowedItems();

    /**
     * Get all items a user has not returned
     *
     * @param userId the user
     * @return all non-returned items
     */
    List<BorrowItem> findAllByUserIdAndReturnDateIsNull(Integer userId);

    /**
     * Get all items a user has not returned by a specific request status
     *
     * @param userId        the user
     * @param requestStatus the status of the request
     * @return all non-returned items with the given request status
     */
    @Query("SELECT b FROM BorrowItem b LEFT JOIN b.request r WHERE b.user.id = :userId AND b.returnDate IS NULL AND (r IS NULL OR r.status = :requestStatus)")
    List<BorrowItem> findAllByUserIdAndReturnDateIsNullAndRequestStatus(Integer userId, ResponseStatus requestStatus);

    /**
     * Get all items a user has returned
     *
     * @param userId the user
     * @return all returned items
     */
    List<BorrowItem> findAllByUserIdAndReturnDateIsNotNull(Integer userId);

}
