package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.ItemDamage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemDamageRepository extends JpaRepository<ItemDamage, Integer> {
    Optional<List<ItemDamage>> findAllByBorrowId(Integer borrowID);
}
