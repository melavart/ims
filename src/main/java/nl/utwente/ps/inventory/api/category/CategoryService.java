package nl.utwente.ps.inventory.api.category;

import nl.utwente.ps.inventory.api.exception.CategoryNotFoundException;
import nl.utwente.ps.inventory.api.exception.VariableNotFoundException;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import nl.utwente.ps.inventory.repository.CategoryRepository;
import nl.utwente.ps.inventory.repository.VariableRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {


    private final CategoryRepository categoryRepository;
    private final VariableRepository variableRepository;

    private final CategoryMapper mapper;


    public CategoryService(CategoryRepository categoryRepository, VariableRepository variableRepository, CategoryMapper mapper) {
        this.categoryRepository = categoryRepository;
        this.variableRepository = variableRepository;
        this.mapper = mapper;
    }


    public List<BaseCategoryDTO> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream().map(mapper::categoryToBaseCategoryDTO).toList();
    }

    public CategoryDTO getCategoryById(Integer id) {
        Category category =  categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
        return mapper.categoryToCategoryDTO(category);
    }

    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category = new Category(null, categoryDTO.getName(), null, null);
        return mapper.categoryToCategoryDTO(category);
    }

    public void deleteCategory(CategoryDTO categoryDTO) {
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        categoryRepository.delete(category);
    }

    public List<VariableDTO> getVariables(CategoryDTO categoryDTO) {
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        List<Variable> variables = variableRepository.getByCategory(category);
        return variables.stream().map(mapper::variableToVariableDTO).toList();
    }

    public VariableDTO getVariableById(CategoryDTO categoryDTO, Integer id) {
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        Variable variable = variableRepository.findByIdAndCategory(id, category)
                .orElseThrow(() -> new VariableNotFoundException("Variable " + id + " does not exist in category " + id));
        return mapper.variableToVariableDTO(variable);
    }

    public VariableDTO addVariable(CategoryDTO categoryDTO, VariableDTO variableDTO) {
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        Variable variable = mapper.variableDTOtoVariable(variableDTO);
        variable.setCategory(category);

        return mapper.variableToVariableDTO(variableRepository.save(variable));
    }

    public void deleteVariable(CategoryDTO categoryDTO, VariableDTO variableDTO) {
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        Variable variable = mapper.variableDTOtoVariable(variableDTO);
        variable.setCategory(category);


    }


}
