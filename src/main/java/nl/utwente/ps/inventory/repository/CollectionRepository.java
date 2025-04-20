package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.ItemCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CollectionRepository extends JpaRepository<ItemCollection, Integer>, JpaSpecificationExecutor<ItemCollection> {

    boolean existsByName(String name);

    List<ItemCollection> getCollectionsByCategory(Category category);

    Optional<ItemCollection> findByName(String name);
}