package nl.utwente.ps.inventory.api.itemvar;


import nl.utwente.ps.inventory.database.Variable;
import nl.utwente.ps.inventory.repository.VariableRepository;
import nl.utwente.ps.inventory.specification.VariableSpecification;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/itemvar")
public class ItemVariableController {

    private final VariableRepository variableRepository;

    ItemVariableController(VariableRepository variableRepository) {
        this.variableRepository = variableRepository;
    }

    @GetMapping("/")
    List<ItemVariableDTO> getAllVariables(@RequestParam(required = false, name = "category") Integer categoryId,
                                          @RequestParam(required = false, name = "variable") String variableName) {

        // find all variables matching the given parameters and map it to an ItemVariableDTO
        return variableRepository.findAll(VariableSpecification.filterBy(categoryId, variableName, false))
                .stream().map(ItemVariableDTO::new).toList();

    }

}
