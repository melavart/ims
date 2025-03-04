package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Variable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VariableRepository extends JpaRepository<Variable, Integer> {
}
