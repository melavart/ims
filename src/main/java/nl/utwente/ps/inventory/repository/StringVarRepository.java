package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.StringVar;
import nl.utwente.ps.inventory.database.TypeVarId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing {@link StringVar} entities.
 *
 * <p>
 * <b>WARNING</b> This repository is intended for internal use only.
 * Please use {@link TypeVarService} instead.
 * </p>
 *
 * @see TypeVarService
 */
public interface StringVarRepository extends JpaRepository<StringVar, TypeVarId>, BaseTypeVarRepository<StringVar> {
    Optional<List<StringVar>> findAllByValue(String value);
}
