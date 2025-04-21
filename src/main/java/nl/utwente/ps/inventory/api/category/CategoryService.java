package nl.utwente.ps.inventory.api.category;

import nl.utwente.ps.inventory.api.exception.*;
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

    private final CategoryMapper categoryMapper;
    private final VariableMapper variableMapper;


    public CategoryService(CategoryRepository categoryRepository, VariableRepository variableRepository, CategoryMapper categoryMapper, VariableMapper variableMapper) {
        this.categoryRepository = categoryRepository;
        this.variableRepository = variableRepository;
        this.categoryMapper = categoryMapper;
        this.variableMapper = variableMapper;
    }

    public List<BaseCategoryDTO> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream().map(categoryMapper::toBaseCategoryDTO).toList();
    }

    public BaseCategoryDTO getCategoryById(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        return categoryMapper.toBaseCategoryDTO(category);
    }

    public BaseCategoryDTO updateCategory(BaseCategoryDTO updatedCategoryDTO) {
        BaseCategoryDTO categoryDTO = getCategoryById(updatedCategoryDTO.getId());

        if (updatedCategoryDTO.getName() == null) {
            throw new InvalidCategoryException("Category name cannot be null");
        }

        categoryDTO.setName(updatedCategoryDTO.getName());

        Category category = categoryRepository.save(categoryMapper.toEntity(categoryDTO));
        return categoryMapper.toBaseCategoryDTO(category);
    }

    public CategoryDTO createCategory(BaseCategoryDTO categoryDTO) {

        if (categoryDTO.getName() == null) {
            throw new InvalidCategoryException("Category name cannot be null");
        }

        if (categoryRepository.getByName(categoryDTO.getName()) != null) {
            throw new CategoryAlreadyExistsException(categoryDTO.getName());
        }

        Category category = new Category(null, categoryDTO.getName());
        category = categoryRepository.save(category);
        return categoryMapper.toCategoryDTO(category);
    }

    @Transactional
    public void deleteCategory(Integer categoryId) {
        BaseCategoryDTO categoryDTO = getCategoryById(categoryId);
        Category category = categoryMapper.toEntity(categoryDTO);

        variableRepository.removeVariablesByCategory(category);
        categoryRepository.delete(category);
    }

    public List<VariableDTO> getVariables(Integer categoryId) {
        BaseCategoryDTO categoryDTO = getCategoryById(categoryId);
        Category category = categoryMapper.toEntity(categoryDTO);
        List<Variable> variables = variableRepository.findAllByCategory(category);
        return variables.stream().map(variableMapper::variableToVariableDTO).toList();
    }

    public VariableDTO getVariableById(Integer categoryId, Integer variableId) {
        BaseCategoryDTO categoryDTO = getCategoryById(categoryId);
        Category category = categoryMapper.toEntity(categoryDTO);
        Variable variable = variableRepository.findByIdAndCategory(variableId, category)
                .orElseThrow(() -> new VariableNotFoundException(variableId, category.getId()));
        return variableMapper.variableToVariableDTO(variable);
    }

    public VariableDTO addVariable(Integer categoryId, VariableDTO variableDTO) {
        BaseCategoryDTO categoryDTO = getCategoryById(categoryId);
        variableDTO.setId(null); // make sure ID is unset
        Category category = categoryMapper.toEntity(categoryDTO);
        Variable variable = variableMapper.variableDTOToVariable(variableDTO);
        variable.setCategory(category);

        return variableMapper.variableToVariableDTO(variableRepository.save(variable));
    }

    public void deleteVariable(Integer categoryId, Integer variableId) {
        VariableDTO variableDTO = getVariableById(categoryId, variableId);
        Variable variable = variableMapper.variableDTOToVariable(variableDTO);
        variableRepository.delete(variable);
    }

    @Transactional
    public void deleteAll() {
        variableRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    public boolean categoryExists(Integer id) {
        return categoryRepository.existsById(id);
    }

    public void updateVariable(Integer categoryId, VariableDTO updatedVariableDTO) {
        VariableDTO variableDTO = getVariableById(categoryId, updatedVariableDTO.getId());

        // variable types cannot change
        if (!updatedVariableDTO.getType().equals(variableDTO.getType())) {
            throw new VariableUpdateException(variableDTO.getId(),
                    String.format("Types cannot be updated. Got: %s, Expected: %s",
                            updatedVariableDTO.getType(), variableDTO.getType()
                    ));
        }

        if (updatedVariableDTO.getName() == null) {
            throw new VariableUpdateException(variableDTO.getId(), "Name cannot be null");
        }

        variableDTO.setName(updatedVariableDTO.getName());


        variableRepository.save(variableMapper.variableDTOToVariable(variableDTO));
    }

}
