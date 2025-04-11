package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing {@link Variable} entities.
 */
public interface VariableRepository extends JpaRepository<Variable, Integer>, JpaSpecificationExecutor<Variable> {

    /**
     * Find a variable by its ID and category
     */
    Optional<Variable> findByIdAndCategory(Integer id, Category category);

    List<Variable> findAllByCategory(Category category);

    List<Variable> findAllByName(String name);

    List<Variable> findAllByNameAndCategory(String name, Category category);

    void removeVariablesByCategory(Category category);
}
