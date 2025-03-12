package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.BoolVar;
import nl.utwente.ps.inventory.database.TypeVarId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoolVarRepository extends JpaRepository<BoolVar, TypeVarId>, BaseTypeVarRepository<BoolVar> {
}
