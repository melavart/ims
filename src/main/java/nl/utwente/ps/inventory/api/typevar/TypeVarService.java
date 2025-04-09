package nl.utwente.ps.inventory.api.typevar;

import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.VariableService;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.exception.InvalidTypeVarException;
import nl.utwente.ps.inventory.api.exception.ValueForVariableNotFoundException;
import nl.utwente.ps.inventory.api.exception.VariableValueTypeMismatchException;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.collection.BaseCollectionDTO;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.TypeVarMapper;
import nl.utwente.ps.inventory.mappers.VariableMapper;
import nl.utwente.ps.inventory.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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

    public TypeVarService(BoolVarRepository boolVarRepository, IntVarRepository intVarRepository, DoubleVarRepository doubleVarRepository, StringVarRepository stringVarRepository, VariableRepository variableRepository, CollectionMapper itemMapper, CategoryMapper categoryMapper, TypeVarMapper typeVarMapper, VariableMapper variableMapper, VariableService variableService) {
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
    public TypeVarDTO<?> updateTypeVar(TypeVarIdDTO id, TypeVarDTO<?> variable) {
        TypeVarId entity = typeVarMapper.typeVarIdToEntity(id);
        TypeVar<?> updatedVariable = typeVarMapper.generalTypeVarToEntity(variable);
        VariableDTO var = variableService.getVariableById(entity.getVariableId());
        BaseTypeVarRepository<? extends TypeVar<?>> repository = repositories.get(var.getType());
        TypeVar<?> varToUpdate = repository.findById(entity).orElseThrow(() -> new ValueForVariableNotFoundException("Value for variable "+ variable.getId() + " not found"));
        changeValueTypeVar(updatedVariable, varToUpdate);

        return typeVarMapper.generalTypeVarToDTO(varToUpdate);
    }

    @Transactional
    public void changeValueTypeVar(TypeVar<?> updatedVariable, TypeVar<?> varToUpdate){

        switch (updatedVariable) {
            case BoolVar boolVar when varToUpdate instanceof BoolVar toUpdate -> {
                toUpdate.setValue(boolVar.getValue());
            }
            case IntVar intVar when varToUpdate instanceof IntVar toUpdate -> {
                toUpdate.setValue(intVar.getValue());
            }
            case DoubleVar doubleVar when varToUpdate instanceof DoubleVar toUpdate -> {
                    toUpdate.setValue(doubleVar.getValue());
            }
            case StringVar stringVar when varToUpdate instanceof StringVar toUpdate -> {
                    toUpdate.setValue(stringVar.getValue());
            }
            default -> throw new VariableValueTypeMismatchException("Initial variable has type "+ varToUpdate.getClass().getSimpleName()+ " but the provided has type "+ updatedVariable.getClass().getSimpleName());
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
    public TypeVarDTO<?> createTypeVar(BaseCollectionDTO collection, VariableDTO variable, TypeVarDTO<?> typeVar) {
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
