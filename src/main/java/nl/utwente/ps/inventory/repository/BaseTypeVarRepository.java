package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.TypeVar;
import nl.utwente.ps.inventory.database.Variable;

import java.util.List;

/**
 * An interface implementing all functions a TypeVar repository should have
 *
 * @param <T> the TypeVar class
 */
interface BaseTypeVarRepository<T extends TypeVar<?>> {

    List<T> findAllByItem(ItemCollection item);

    List<T> findAllByVariable(Variable variable);
}
