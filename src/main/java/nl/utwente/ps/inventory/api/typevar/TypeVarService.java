package nl.utwente.ps.inventory.api.typevar;

import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableService;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.exception.CategoryNotFoundException;
import nl.utwente.ps.inventory.api.exception.InvalidTypeVarException;
import nl.utwente.ps.inventory.api.exception.VariableNotFoundException;
import nl.utwente.ps.inventory.api.exception.VariableValueTypeMismatchException;
import nl.utwente.ps.inventory.api.filtering.FilterVarDTO;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.TypeVarMapper;
import nl.utwente.ps.inventory.mappers.VariableMapper;
import nl.utwente.ps.inventory.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.*;

/**
 * Service for managing {@link BaseTypeVarRepository} repositories
 *
 * @see BaseTypeVarRepository
 */
@Service
public class TypeVarService {

    private final Map<VariableType, BaseTypeVarRepository<? extends TypeVar<?>>> repositories;

    private final VariableRepository variableRepository;

    private final CollectionMapper itemMapper;
    private final CategoryMapper categoryMapper;
    private final TypeVarMapper typeVarMapper;
    private final VariableMapper variableMapper;
    private final VariableService variableService;
    private final CategoryService categoryService;

    public TypeVarService(BoolVarRepository boolVarRepository, IntVarRepository intVarRepository, DoubleVarRepository doubleVarRepository, StringVarRepository stringVarRepository, VariableRepository variableRepository, CollectionMapper itemMapper, CategoryMapper categoryMapper, TypeVarMapper typeVarMapper, VariableMapper variableMapper, VariableService variableService, CategoryService categoryService) {
        this.variableRepository = variableRepository;
        this.itemMapper = itemMapper;
        this.categoryMapper = categoryMapper;
        this.typeVarMapper = typeVarMapper;
        this.variableMapper = variableMapper;
        this.variableService = variableService;

        repositories = new EnumMap<>(VariableType.class);
        repositories.put(VariableType.BOOL, boolVarRepository);
        repositories.put(VariableType.INT, intVarRepository);
        repositories.put(VariableType.DOUBLE, doubleVarRepository);
        repositories.put(VariableType.STRING, stringVarRepository);
        this.categoryService = categoryService;
    }

    /**
     * Find all type variables of an item.
     *
     * @param item the item
     * @return the item variables
     */
    @Transactional
    public List<TypeVarDTO<?>> findAllByItem(CollectionDTO item) {
        List<TypeVarDTO<?>> variables = new ArrayList<>();

        for (BaseTypeVarRepository<? extends TypeVar<?>> repository : repositories.values()) {
            @SuppressWarnings("unchecked") // stop IntelliJ from complaining about Java magic
            List<TypeVar<?>> typeVars = (List<TypeVar<?>>) repository.findAllByItem(itemMapper.collectionToCollectionEntity(item));

            variables.addAll(typeVarMapper.generalTypeVarListToDTO(typeVars));
        }

        return variables;
    }

    /**
     * Find all type variables by their variable.
     *
     * @param variable the variable
     * @return the variable's values
     */
    @Transactional
    public List<TypeVarDTO<?>> findAllByVariable(VariableDTO variable) {
        return findAllByVariableEntity(variableMapper.variableDTOToVariable(variable));
    }

    /**
     * Non-transactional method to get all type var dto's related to the given variable entity.
     * <p>
     * This method is non-transactional so that it can be used in other functions
     *
     * @param variable the variable entity
     * @return list of all type var DTO's of the variable
     */
    private List<TypeVarDTO<?>> findAllByVariableEntity(Variable variable) {
        List<TypeVarDTO<?>> variables = new ArrayList<>();

        for (BaseTypeVarRepository<? extends TypeVar<?>> repository : repositories.values()) {
            @SuppressWarnings("unchecked") // stop IntelliJ from complaining about Java magic
            List<TypeVar<?>> typeVars = (List<TypeVar<?>>) repository.findAllByVariable(variable);

            variables.addAll(typeVarMapper.generalTypeVarListToDTO(typeVars));
        }

        return variables;
    }
    @Transactional
    public TypeVarDTO<?> updateTypeVar(TypeVarIdDTO id, TypeVarDTO<?> variable, CollectionDTO collection) {
        TypeVarId entity = typeVarMapper.typeVarIdToEntity(id);
        TypeVar<?> updatedVariable = typeVarMapper.generalTypeVarToEntity(variable);
        VariableDTO var = variableService.getVariableById(entity.getVariableId());
        BaseTypeVarRepository<? extends TypeVar<?>> repository = repositories.get(var.getType());

        Optional<? extends TypeVar<?>> optionalVar = repository.findById(entity);

        TypeVar<?> varToUpdate;

        if (optionalVar.isPresent()) {
            varToUpdate = optionalVar.get();
            changeValueTypeVar(updatedVariable, varToUpdate);
            return typeVarMapper.generalTypeVarToDTO(varToUpdate);
        } else {
            try {
                categoryService.getVariableById(collection.getCategory(), var.getId());
                return createTypeVar(collection, var, variable);
            } catch (VariableNotFoundException e) {
                throw new VariableNotFoundException("Variable you are trying to update does not exist in the collection category");
            }
        }
    }

    @Transactional
    public void changeValueTypeVar(TypeVar<?> updatedVariable, TypeVar<?> varToUpdate){

        switch (updatedVariable) {
            case BoolVar boolVar when varToUpdate instanceof BoolVar toUpdate -> toUpdate.setValue(boolVar.getValue());
            case IntVar intVar when varToUpdate instanceof IntVar toUpdate -> toUpdate.setValue(intVar.getValue());
            case DoubleVar doubleVar when varToUpdate instanceof DoubleVar toUpdate -> toUpdate.setValue(doubleVar.getValue());
            case StringVar stringVar when varToUpdate instanceof StringVar toUpdate -> toUpdate.setValue(stringVar.getValue());
            default -> throw new VariableValueTypeMismatchException("Initial variable has type "+ varToUpdate.getClass().getSimpleName()+ " but the provided has type "+ updatedVariable.getClass().getSimpleName());
        }
    }


    public Set<? extends TypeVarDTO<? extends Serializable>> getTypeVarsByValue(FilterVarDTO filter) {
        Object rawValue = filter.getValue();
        switch (rawValue) {
            case Boolean value -> {
                BoolVarRepository repo = (BoolVarRepository) repositories.get(VariableType.BOOL);
                List<BoolVar> entities = repo.findAllByValue(value).orElseThrow( () -> new InvalidTypeVarException("No BoolVar found with value: " + value));
                return new HashSet<>(typeVarMapper.boolTypeVarListToDTO(entities));
            }
            case Integer value -> {
                IntVarRepository repo = (IntVarRepository) repositories.get(VariableType.INT);
                List<IntVar> entities = repo.findAllByValue(value).orElseThrow( () -> new InvalidTypeVarException("No IntVar found with value: " + value));
                return new HashSet<>(typeVarMapper.intTypeVarListToDTO(entities));
            }
            case Double value -> {
                DoubleVarRepository repo = (DoubleVarRepository) repositories.get(VariableType.DOUBLE);
                List<DoubleVar> entities = repo.findAllByValue(value).orElseThrow( () -> new InvalidTypeVarException("No DoubleVar found with value: " + value));
                return new HashSet<>(typeVarMapper.doubleTypeVarListToDTO(entities));
            }
            case String value -> {
                StringVarRepository repo = (StringVarRepository) repositories.get(VariableType.STRING);
                List<StringVar> entities = repo.findAllByValue(value).orElseThrow( () -> new InvalidTypeVarException("No StringVar found with value: " + value));
                return new HashSet<>(typeVarMapper.stringTypeVarListToDTO(entities));
            }
            case null, default -> throw new InvalidTypeVarException("Bad filter value");
        }
    }
    /**
     * Find all variable values by a category.
     *
     * @param category the category
     * @return all variable values of the respective category variables
     */
    @Transactional
    public List<TypeVarDTO<?>> findAllByCategory(BaseCategoryDTO category) {
        List<TypeVarDTO<?>> variableValues = new ArrayList<>();

        // get all variables in the category
        List<Variable> variables = variableRepository.findAllByCategory(categoryMapper.categoryDTOtoCategory(category));

        for (Variable variable : variables) {
            variableValues.addAll(findAllByVariableEntity(variable));
        }

        return variableValues;
    }

    @Transactional
    public TypeVarDTO<?> createTypeVar(CollectionDTO collection, VariableDTO variable, TypeVarDTO<?> typeVar) {
        typeVar.setId(new TypeVarIdDTO(collection.getId(), variable.getId()));

        BaseTypeVarRepository<?> repository = repositories.get(variable.getType());
        TypeVar<?> result = repository.save(typeVarMapper.generalTypeVarToEntity(typeVar));
        return typeVarMapper.generalTypeVarToDTO(result);
    }

    @Transactional
    public void deleteAll() {
        for (BaseTypeVarRepository<? extends TypeVar<?>> repository : repositories.values()) {
            repository.deleteAll();
        }
    }

}
