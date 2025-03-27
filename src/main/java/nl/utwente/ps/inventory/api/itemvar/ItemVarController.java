package nl.utwente.ps.inventory.api.itemvar;

import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.exception.ItemVarException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/itemvar")
public class ItemVarController {

    private final CategoryService categoryService;
    private final ItemVarService itemVarService;

    public ItemVarController(CategoryService categoryService, ItemVarService itemVarService) {
        this.categoryService = categoryService;
        this.itemVarService = itemVarService;
    }

    @GetMapping("/")
    public List<ItemVarDTO> getItemVars(@RequestParam(name="category") Optional<Integer> categoryId, @RequestParam(name="variable") Optional<String> variableName) {

        BaseCategoryDTO category;

        if (variableName.isPresent() && categoryId.isPresent()) {
            category = categoryService.getCategoryById(categoryId.get());
            return List.of(itemVarService.getByVariableNameAndCategory(variableName.get(), category));
        }

        if (variableName.isPresent()) {
            return List.of(itemVarService.getByVariableName(variableName.get()));
        }

        if (categoryId.isPresent()) {
            category = categoryService.getCategoryById(categoryId.get());
            return itemVarService.getAllByCategory(category);
        }

        return itemVarService.getAll();
    }

}
