package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing {@link BaseTypeVarRepository} repositories
 *
 * @see BaseTypeVarRepository
 */
@Service
public class TypeVarService {


    private final List<BaseTypeVarRepository<? extends TypeVar<?>>> repositories;


    public TypeVarService(BoolVarRepository boolVarRepository, IntVarRepository intVarRepository, DoubleVarRepository doubleVarRepository, StringVarRepository stringVarRepository) {
        repositories = List.of(
                boolVarRepository,
                intVarRepository,
                doubleVarRepository,
                stringVarRepository
        );
    }

    /**
     * Find all type variables of an item.
     *
     * @param item the item
     * @return the item variables
     */
    public List<TypeVar<?>> findAllByItem(ItemCollection item) {
        List<TypeVar<?>> variables = new ArrayList<>();

        for (BaseTypeVarRepository<? extends TypeVar<?>> repository : repositories) {
            variables.addAll(repository.findAllByItem(item));
        }

        return variables;
    }

    /**
     * Find all type variables by their variable.
     *
     * @param variable the variable
     * @return the variable's values
     */
    public List<TypeVar<?>> findAllByVariable(Variable variable) {
        List<TypeVar<?>> variables = new ArrayList<>();

        for (BaseTypeVarRepository<? extends TypeVar<?>> repository : repositories) {
            variables.addAll(repository.findAllByVariable(variable));
        }

        return variables;
    }

    /**
     * Find all variable values by a category.
     *
     * @param category the category
     * @return all variable values of the respective category variables
     */
    public List<TypeVar<?>> findAllByCategory(Category category) {
        List<TypeVar<?>> variables = new ArrayList<>();

        for (Variable variable : category.getVariables()) {
            variables.addAll(findAllByVariable(variable));
        }

        return variables;
    }
    public TypeVar<?> createTypeVar(String type) {
        return switch (type.toLowerCase()) {
            case "bool" -> new BoolVar();
            case "int" -> new IntVar();
            case "double" -> new DoubleVar();
            case "string" -> new StringVar();
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        };
    }

}
