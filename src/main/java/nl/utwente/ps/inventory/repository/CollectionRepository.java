package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.ItemCollection;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CollectionRepository extends JpaRepository<ItemCollection, Integer> {
    
}