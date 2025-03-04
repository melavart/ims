package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
}
