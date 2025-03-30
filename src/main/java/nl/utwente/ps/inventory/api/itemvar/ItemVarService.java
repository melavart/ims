package nl.utwente.ps.inventory.api.itemvar;

import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.mappers.VariableMapper;
import nl.utwente.ps.inventory.repository.VariableRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ItemVarService {


    private final VariableRepository variableRepository;
    private final VariableMapper variableMapper;
    private final CategoryMapper categoryMapper;
    private final TypeVarService typeVarService;
    private final CategoryService categoryService;

    public ItemVarService(VariableRepository variableRepository, VariableMapper variableMapper, CategoryMapper categoryMapper, TypeVarService typeVarService, TypeVarService typeVarService1, CategoryService categoryService) {
        this.variableRepository = variableRepository;
        this.variableMapper = variableMapper;
        this.categoryMapper = categoryMapper;
        this.typeVarService = typeVarService1;
        this.categoryService = categoryService;
    }

    /**
     * Get all variables with the given name
     * @param name the variable name
     * @return all variables with that name
     */
    private List<VariableDTO> getVariablesByName(String name) {

        return variableRepository.findAllByName(name).stream()
                .map(variableMapper::variableToVariableDTO).toList();

    }

    /**
     * Get all variables with the given name in the category
     * @param name the name of the variable
     * @param category the category to search
     * @return all variables that match
     */
    private List<VariableDTO> getVariablesByNameAndCategory(String name, BaseCategoryDTO category) {

        Category categoryEntity = categoryMapper.categoryDTOtoCategory(category);
        return variableRepository.findAllByNameAndCategory(name, categoryEntity).stream()
                .map(variableMapper::variableToVariableDTO).toList();

    }

    public ItemVarDTO getByVariableName(String variableName) {

        ItemVarDTO itemVar = new ItemVarDTO();
        itemVar.setName(variableName);

        Set<Object> values = new HashSet<>();
        for(VariableDTO variable : getVariablesByName(variableName)) {
            typeVarService.findAllByVariable(variable)
                    .forEach(typeVar -> values.add(typeVar.getValue()));
        }
        itemVar.setValues(values);

        return itemVar;
    }

    public ItemVarDTO getByVariableNameAndCategory(String variableName, BaseCategoryDTO category) {

        ItemVarDTO itemVar = new ItemVarDTO();
        itemVar.setName(variableName);

        Set<Object> values = new HashSet<>();
        for(VariableDTO variable : getVariablesByNameAndCategory(variableName, category)) {
            typeVarService.findAllByVariable(variable)
                    .forEach(typeVar -> values.add(typeVar.getValue()));
        }
        itemVar.setValues(values);

        return itemVar;
    }

    public List<ItemVarDTO> getAllByCategory(BaseCategoryDTO category) {
        Map<String, ItemVarDTO> itemVars = new HashMap<>();

        getAllFromCategory(itemVars, category);

        return itemVars.values().stream().toList();
    }

    public List<ItemVarDTO> getAll() {
        Map<String, ItemVarDTO> itemVars = new HashMap<>();

        for (BaseCategoryDTO category : categoryService.getAllCategories()) {
            getAllFromCategory(itemVars, category);
        }

        return itemVars.values().stream().toList();
    }

    private void getAllFromCategory(Map<String, ItemVarDTO> itemVars, BaseCategoryDTO category) {
        for(VariableDTO variable : categoryService.getVariables(category)) {
            ItemVarDTO itemVar;
            if (itemVars.containsKey(variable.getName())) {
                itemVar = itemVars.get(variable.getName());
            } else {
                itemVar = new ItemVarDTO(variable.getName(), new HashSet<>());
            }

            typeVarService.findAllByVariable(variable)
                    .forEach(typeVar -> itemVar.getValues().add(typeVar.getValue()));

            itemVars.put(variable.getName(), itemVar);
        }
    }
}
