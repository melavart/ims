package nl.utwente.ps.inventory.api.typevar;

import jakarta.el.VariableMapper;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryMapper;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.TypeVarMapper;
import nl.utwente.ps.inventory.repository.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing {@link BaseTypeVarRepository} repositories
 *
 * @see BaseTypeVarRepository
 */
@Service
public class TypeVarService {


    private final Map<VariableType, BaseTypeVarRepository<? extends TypeVar<?>>> repositories;

    private final VariableRepository variableRepository;

    private final TypeVarMapper mapper;
    private final CollectionMapper itemMapper;
    private final CategoryMapper categoryMapper;
    private final TypeVarMapper typeVarMapper;


    public TypeVarService(BoolVarRepository boolVarRepository, IntVarRepository intVarRepository, DoubleVarRepository doubleVarRepository, StringVarRepository stringVarRepository, VariableRepository variableRepository, TypeVarMapper mapper, CollectionMapper itemMapper, CategoryMapper categoryMapper, TypeVarMapper typeVarMapper) {
        this.variableRepository = variableRepository;
        this.mapper = mapper;
        this.itemMapper = itemMapper;
        this.categoryMapper = categoryMapper;
        this.typeVarMapper = typeVarMapper;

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
    public Set<TypeVarDTO<?>> findAllByItem(CollectionDTO item) {
        Set<TypeVarDTO<?>> variables = new HashSet<>();

        for (BaseTypeVarRepository<? extends TypeVar<?>> repository : repositories.values()) {
            Set<TypeVar<?>> typeVars = (Set<TypeVar<?>>) repository.findAllByItem(itemMapper.collectionToCollectionEntity(item));

            variables.addAll(mapper.generalTypeVarSetToDTO(typeVars));
        }

        return variables;
    }

    /**
     * Find all type variables by their variable.
     *
     * @param variable the variable
     * @return the variable's values
     */
    public Set<TypeVarDTO<?>> findAllByVariable(VariableDTO variable) {
        Set<TypeVarDTO<?>> variables = new HashSet<>();

        for (BaseTypeVarRepository<? extends TypeVar<?>> repository : repositories.values()) {
            Set<TypeVar<?>> typeVars = (Set<TypeVar<?>>) repository.findAllByVariable(categoryMapper.variableDTOtoVariable(variable));
            variables.addAll(mapper.generalTypeVarSetToDTO(typeVars));
        }

        return variables;
    }

    /**
     * Find all variable values by a category.
     *
     * @param category the category
     * @return all variable values of the respective category variables
     */
    public Set<TypeVarDTO<?>> findAllByCategory(CategoryDTO category) {
        Set<TypeVarDTO<?>> variableValues = new HashSet<>();

        // get all variables in the category
        List<VariableDTO> variables = variableRepository.getByCategory(categoryMapper.categoryDTOtoCategory(category))
                .stream().map(categoryMapper::variableToVariableDTO).toList();

        for (VariableDTO variable : variables) {
            variableValues.addAll(findAllByVariable(variable));
        }

        return variableValues;
    }

    public TypeVarDTO<?> createTypeVar(CollectionDTO collection, VariableDTO variable, TypeVarDTO<?> typeVar) {
        typeVar.setId(new TypeVarIdDTO(collection.getId(), variable.getId()));

        BaseTypeVarRepository<?> repository = repositories.get(variable.getType());
        TypeVar<?> result = repository.save(typeVarMapper.generalTypeVarToEntity(typeVar));
        return typeVarMapper.generalTypeVarToDTO(result);
    }

    public void deleteAll(){
        variableRepository.deleteAll();
    }

}
