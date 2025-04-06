package nl.utwente.ps.inventory.api.category;

import nl.utwente.ps.inventory.api.exception.CategoryAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.CategoryNotFoundException;
import nl.utwente.ps.inventory.api.exception.VariableNotFoundException;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.mappers.VariableMapper;
import nl.utwente.ps.inventory.repository.CategoryRepository;
import nl.utwente.ps.inventory.repository.VariableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {


    private final CategoryRepository categoryRepository;
    private final VariableRepository variableRepository;

    private final CategoryMapper mapper;
    private final VariableMapper varMapper;


    public CategoryService(CategoryRepository categoryRepository, VariableRepository variableRepository, CategoryMapper mapper, VariableMapper varMapper) {
        this.categoryRepository = categoryRepository;
        this.variableRepository = variableRepository;
        this.mapper = mapper;
        this.varMapper = varMapper;
    }

    @Transactional
    public List<BaseCategoryDTO> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream().map(mapper::categoryToBaseCategoryDTO).toList();
    }

    @Transactional
    public BaseCategoryDTO getCategoryById(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        return mapper.categoryToBaseCategoryDTO(category);
    }

    @Transactional
    public CategoryDTO createCategory(BaseCategoryDTO categoryDTO) {
        if (categoryRepository.getByName(categoryDTO.getName()) != null) {
            throw new CategoryAlreadyExistsException(categoryDTO.getName());
        }

        Category category = new Category(null, categoryDTO.getName());
        category = categoryRepository.save(category);
        return mapper.categoryToCategoryDTO(category);
    }

    @Transactional
    public void deleteCategory(BaseCategoryDTO categoryDTO) {
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        categoryRepository.delete(category);
    }

    @Transactional
    public List<VariableDTO> getVariables(BaseCategoryDTO categoryDTO) {
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        List<Variable> variables = variableRepository.findAllByCategory(category);
        return variables.stream().map(varMapper::variableToVariableDTO).toList();
    }

    @Transactional
    public VariableDTO getVariableById(BaseCategoryDTO categoryDTO, Integer id) {
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        Variable variable = variableRepository.findByIdAndCategory(id, category)
                .orElseThrow(() -> new VariableNotFoundException("Variable '" + id + "' does not exist in category '" + category.getId() + "'"));
        return varMapper.variableToVariableDTO(variable);
    }

    @Transactional
    public VariableDTO addVariable(BaseCategoryDTO categoryDTO, VariableDTO variableDTO) {
        variableDTO.setId(null); // make sure ID is unset
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        Variable variable = varMapper.variableDTOToVariable(variableDTO);
        variable.setCategory(category);

        return varMapper.variableToVariableDTO(variableRepository.save(variable));
    }

    @Transactional
    public void deleteVariable(BaseCategoryDTO categoryDTO, VariableDTO variableDTO) {
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        Variable variable = varMapper.variableDTOToVariable(variableDTO);
        variable.setCategory(category);

        variableRepository.delete(variable);
    }

    @Transactional
    public void deleteAll() {
        variableRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Transactional
    public boolean categoryExists(Integer id) {
        return categoryRepository.existsById(id);
    }

    @Transactional
    public void updateVariable(BaseCategoryDTO categoryDTO, VariableDTO variableDTO) {
        Category category = mapper.categoryDTOtoCategory(categoryDTO);
        Variable variable = varMapper.variableDTOToVariable(variableDTO);
        variable.setCategory(category);

        variableRepository.save(variable);
    }

}
