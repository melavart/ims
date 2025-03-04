package nl.utwente.ps.inventory.api;


import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import nl.utwente.ps.inventory.repository.CategoryRepository;
import nl.utwente.ps.inventory.repository.VariableRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PostMapping("/")
    Category newCategory(@RequestBody Category category) {
        return categoryRepository.save(category);
    }

    @GetMapping("/{id}")
    Category one(@PathVariable Integer id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @DeleteMapping("/{id}")
    void deleteCategory(@PathVariable Integer id) {
        categoryRepository.deleteById(id);
    }

    @PostMapping("/{id}/add")
    Variable newVariable(@PathVariable Integer id, @RequestBody Variable variable) {
        categoryRepository.findById(id).ifPresent(variable::setCategory);
        return variableRepository.save(variable);
    }

}
