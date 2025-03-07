package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.BoolVar;
import nl.utwente.ps.inventory.database.DoubleVar;
import nl.utwente.ps.inventory.database.TypeVarId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoubleVarRepository extends JpaRepository<DoubleVar, TypeVarId>, BaseTypeVarRepository<DoubleVar> {
}
