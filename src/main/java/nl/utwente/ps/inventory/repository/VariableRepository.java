package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VariableRepository extends JpaRepository<Variable, Integer> {

    /**
     * Find a variable by its ID and category
     */
    Optional<Variable> findByIdAndCategory(Integer id, Category category);

}
