package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.BorrowItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowItemRepository extends JpaRepository<BorrowItem, Integer> {
    List<BorrowItem> findAllByRequestId(Integer requestId);
    List<BorrowItem> findAllByUserId(Integer userId);
}
