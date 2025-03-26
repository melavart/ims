package nl.utwente.ps.inventory.api.category;


import nl.utwente.ps.inventory.api.exception.VariableUpdateException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService categoryService;

    CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    List<BaseCategoryDTO> getAllCategories() {
        return categoryService.getAllCategories();
    }

    @Transactional
    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDTO newCategory(@RequestBody CategoryDTO body) {

        // unset the ID, will be auto generated
        body.setId(null);

        // save the category
        CategoryDTO category = categoryService.createCategory(body);

        // save all variables
        List<VariableDTO> variables = new ArrayList<>();
        for (VariableDTO variableBody : body.getVariables()) {
            VariableDTO variable = categoryService.addVariable(category, variableBody);
            variables.add(variable);
        }

        // add the variables to the category
        category.setVariables(variables);
        return category;
    }

    @GetMapping("/{id}")
    CategoryDTO getById(@PathVariable Integer id) {
        BaseCategoryDTO dto = categoryService.getCategoryById(id);
        List<VariableDTO> variables = categoryService.getVariables(dto);

        return new CategoryDTO(dto.getId(), dto.getName(), variables);

    }

    @DeleteMapping("/{id}")
    void deleteCategory(@PathVariable Integer id) {
        BaseCategoryDTO category = categoryService.getCategoryById(id);
        categoryService.deleteCategory(category);
    }

    @PostMapping("/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    VariableDTO newVariable(@PathVariable Integer id, @RequestBody VariableDTO body) {

        BaseCategoryDTO category = categoryService.getCategoryById(id);

        return categoryService.addVariable(category, body);
    }

    @GetMapping("/{id}/{variableId}")
    VariableDTO getVariable(@PathVariable Integer id, @PathVariable Integer variableId) {
        BaseCategoryDTO category = categoryService.getCategoryById(id);

        return categoryService.getVariableById(category, variableId);
    }

    @DeleteMapping("/{id}/{variableId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteVariable(@PathVariable Integer id, @PathVariable Integer variableId) {

        BaseCategoryDTO category = categoryService.getCategoryById(id);
        VariableDTO variable = categoryService.getVariableById(category, variableId);

        categoryService.deleteVariable(category, variable);
    }

    @PutMapping("/{id}/{variableId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void updateVariable(@PathVariable Integer id, @PathVariable Integer variableId, @RequestBody VariableDTO body) {
        BaseCategoryDTO category = categoryService.getCategoryById(id);
        VariableDTO variable = categoryService.getVariableById(category, variableId);

        // variable types cannot change
        if (body.getType() != variable.getType()) {
            throw new VariableUpdateException(variableId,
                    String.format("Types cannot be updated. Got: %s, Expected: %s",
                            body.getType(), variable.getType()
                    ));
        }

        // update the variable name
        variable.setName(body.getName());
        categoryService.updateVariable(category, variable);
    }

}
