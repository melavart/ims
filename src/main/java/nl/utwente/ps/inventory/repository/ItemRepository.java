package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCollection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing {@link nl.utwente.ps.inventory.database.Item} entities.
 */
public interface ItemRepository extends JpaRepository<Item, Integer> {

    List<Item> getAllByItemCollection(ItemCollection itemCollection);


}
