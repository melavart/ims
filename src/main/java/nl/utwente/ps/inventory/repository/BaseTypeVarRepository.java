package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.TypeVar;
import nl.utwente.ps.inventory.database.Variable;

import java.util.List;
import java.util.Set;

/**
 * Base repository for managing {@link TypeVar} entities.
 *
 * @param <T> the TypeVar class
 * @see TypeVarService
 */
public interface BaseTypeVarRepository<T extends TypeVar<?>> {

    Set<T> findAllByItem(ItemCollection item);

    Set<T> findAllByVariable(Variable variable);

    TypeVar<?> save(TypeVar<?> typeVar);
}
