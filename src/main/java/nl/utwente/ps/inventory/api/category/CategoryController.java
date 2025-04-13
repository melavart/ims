package nl.utwente.ps.inventory.api.category;


import nl.utwente.ps.inventory.api.exception.VariableUpdateException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAuthority('Employee')")
    public CategoryDTO newCategory(@RequestBody CategoryDTO body) {

        // unset the ID, will be auto generated
        body.setId(null);

        // save the category
        CategoryDTO category = categoryService.createCategory(body);

        // save all variables
        List<VariableDTO> variables = new ArrayList<>();
        for (VariableDTO variableBody : body.getVariables()) {
            VariableDTO variable = categoryService.addVariable(category.getId(), variableBody);
            variables.add(variable);
        }

        // add the variables to the category
        category.setVariables(variables);
        return category;
    }

    @GetMapping("/{id}")
    CategoryDTO getById(@PathVariable Integer id) {
        BaseCategoryDTO dto = categoryService.getCategoryById(id);
        List<VariableDTO> variables = categoryService.getVariables(dto.getId());

        return new CategoryDTO(dto.getId(), dto.getName(), variables);

    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('Employee')")
    BaseCategoryDTO updateCategory(@PathVariable Integer id, @RequestBody BaseCategoryDTO baseCategoryDTO) {
        baseCategoryDTO.setId(id);

        return categoryService.updateCategory(baseCategoryDTO);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('Employee')")
    void deleteCategory(@PathVariable Integer id) {
        categoryService.deleteCategory(id);
    }

    @PostMapping("/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('Employee')")
    VariableDTO newVariable(@PathVariable Integer id, @RequestBody VariableDTO body) {
        return categoryService.addVariable(id, body);
    }

    @GetMapping("/{id}/{variableId}")
    VariableDTO getVariable(@PathVariable Integer id, @PathVariable Integer variableId) {
        return categoryService.getVariableById(id, variableId);
    }

    @DeleteMapping("/{id}/{variableId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('Employee')")
    void deleteVariable(@PathVariable Integer id, @PathVariable Integer variableId) {
        categoryService.deleteVariable(id, variableId);
    }

    @PutMapping("/{id}/{variableId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('Employee')")
    void updateVariable(@PathVariable Integer id, @PathVariable Integer variableId, @RequestBody VariableDTO body) {
        body.setId(variableId);

        // update the variable name
        categoryService.updateVariable(id, body);
    }

}
