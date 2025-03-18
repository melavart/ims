package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemRepository extends JpaRepository<Item, Integer> {
}