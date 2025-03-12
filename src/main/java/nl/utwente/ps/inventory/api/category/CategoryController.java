package nl.utwente.ps.inventory.api.category;


import nl.utwente.ps.inventory.api.exception.CategoryNotFoundException;
import nl.utwente.ps.inventory.api.exception.VariableNotFoundException;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import nl.utwente.ps.inventory.repository.CategoryRepository;
import nl.utwente.ps.inventory.repository.VariableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final VariableRepository variableRepository;

    CategoryController(CategoryRepository categoryRepository, VariableRepository variableRepository) {
        this.categoryRepository = categoryRepository;
        this.variableRepository = variableRepository;
    }

    @GetMapping("/")
    List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional
    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    public Category newCategory(@RequestBody CategoryDTO body) {
        // save the category
            Category category = categoryRepository.save(body.createCategory());

        // save all variables
        Set<Variable> variables = new HashSet<>();
        for (CategoryVariableDTO variableBody : body.getVariables()) {
            Variable variable = variableBody.createVariable(category);
            variableRepository.save(variable);
            variables.add(variable);
        }

        // add the variables to the category
        category.setVariables(variables);
        return category;
    }

    @GetMapping("/{id}")
    Category one(@PathVariable Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    @DeleteMapping("/{id}")
    void deleteCategory(@PathVariable Integer id) {
        categoryRepository.deleteById(id);
    }

    @PostMapping("/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    Variable newVariable(@PathVariable Integer id, @RequestBody CategoryVariableDTO body) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        return variableRepository.save(body.createVariable(category));
    }

    @GetMapping("/{id}/{variableId}")
    Variable getVariable(@PathVariable Integer id, @PathVariable Integer variableId) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        return variableRepository.findByIdAndCategory(variableId, category)
                .orElseThrow(() -> new VariableNotFoundException("Variable " + id + " does not exist in category " + id));
    }

    @DeleteMapping("/{id}/{variableId}")
    void deleteVariable(@PathVariable Integer id, @PathVariable Integer variableId) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        Variable variable = variableRepository.findByIdAndCategory(variableId, category)
                .orElseThrow(() -> new VariableNotFoundException("Variable " + id + " does not exist in category " + id));

        category.getVariables().remove(variable);
        variableRepository.delete(variable);
    }

}
