package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.ItemDamage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemDamageRepository extends JpaRepository<ItemDamage, Integer> {
}
