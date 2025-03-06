package nl.utwente.ps.inventory.api.category;


import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import nl.utwente.ps.inventory.repository.CategoryRepository;
import nl.utwente.ps.inventory.repository.VariableRepository;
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
    List<Category> all() {
        return categoryRepository.findAll();
    }

    @Transactional
    @PostMapping("/")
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
        return categoryRepository.findById(id).orElseThrow();
    }

    @DeleteMapping("/{id}")
    void deleteCategory(@PathVariable Integer id) {
        categoryRepository.deleteById(id);
    }

    @PostMapping("/{id}")
    Variable newVariable(@PathVariable Integer id, @RequestBody CategoryVariableDTO body) {

        Category category = categoryRepository.findById(id).orElseThrow();
        return variableRepository.save(body.createVariable(category));
    }

    @DeleteMapping("/{id}/{variableId}")
    void deleteVariable(@PathVariable Integer id, @PathVariable Integer variableId) {
        Category category = categoryRepository.findById(id).orElseThrow();
        Variable variable = variableRepository.findByIdAndCategory(variableId, category).orElseThrow();

        category.getVariables().remove(variable);
        variableRepository.delete(variable);
    }

}
