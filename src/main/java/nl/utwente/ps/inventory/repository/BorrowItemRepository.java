package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.BorrowItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BorrowItemRepository extends JpaRepository<BorrowItem, Integer> {
}
