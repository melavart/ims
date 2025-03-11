package nl.utwente.ps.inventory.api.category;


import com.fasterxml.jackson.annotation.JsonView;
import nl.utwente.ps.inventory.api.exception.CategoryNotFoundException;
import nl.utwente.ps.inventory.api.exception.VariableNotFoundException;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService categoryService;


    private final CategoryMapper mapper;

    CategoryController(CategoryService categoryService, CategoryMapper mapper) {
        this.categoryService = categoryService;
        this.mapper = mapper;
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
        return categoryService.getCategoryById(id);
    }

    @DeleteMapping("/{id}")
    void deleteCategory(@PathVariable Integer id) {
        CategoryDTO category = categoryService.getCategoryById(id);
        categoryService.deleteCategory(category);
    }

    @PostMapping("/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    VariableDTO newVariable(@PathVariable Integer id, @RequestBody VariableDTO body) {

        CategoryDTO category = categoryService.getCategoryById(id);

        return categoryService.addVariable(category, body);
    }

    @GetMapping("/{id}/{variableId}")
    VariableDTO getVariable(@PathVariable Integer id, @PathVariable Integer variableId) {
        CategoryDTO category = categoryService.getCategoryById(id);

        return categoryService.getVariableById(category, variableId);
    }

    @DeleteMapping("/{id}/{variableId}")
    void deleteVariable(@PathVariable Integer id, @PathVariable Integer variableId) {

        CategoryDTO category = categoryService.getCategoryById(id);
        VariableDTO variable = categoryService.getVariableById(category, variableId);

        category.getVariables().remove(variable);
        categoryService.deleteVariable(category, variable);
    }

}
