package nl.utwente.ps.inventory.api.filtering;

import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.itemvar.ItemVarDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collections/filter")
public class FilterCollectionController {

    private final FilterCollectionService filterCollectionService;

   FilterCollectionController(FilterCollectionService advancedCollectionService) {
        this.filterCollectionService = advancedCollectionService;
   }

    @GetMapping("/fullSearch")
    List<CollectionDTO> getAllCollectionsByKeyword(@RequestBody String keyword) {
        return filterCollectionService.getCollectionsByKeywordSearch(keyword);
   }
    @GetMapping("/nameSearch")
    List<CollectionDTO> getAllCollectionsByName(@RequestBody String name) {
       return filterCollectionService.getCollectionsByNameSearch(name);
    }
    @GetMapping("/criteria")
    List<CollectionDTO> getAllCollectionsByFields(@RequestBody CollectionSearchCriteriaDTO criteria) {
       return filterCollectionService.searchCollectionsByFields(criteria);
    }
    @GetMapping("/variable")
    List<CollectionDTO> getAllCollectionByVariable(@RequestBody ItemVarDTO variable) {
       return filterCollectionService.getCollectionsByVariable(variable);
    }

    @GetMapping("/variables")
    List<CollectionDTO> getAllCollectionByMultipleVariables(@RequestBody List<ItemVarDTO> variables) {
        return filterCollectionService.getCollectionsByMultipleVariables(variables);
    }

    @GetMapping("/{categoryId}")
    List<CollectionDTO> getAllCollectionsByCategory(@PathVariable Integer categoryId) {
       return filterCollectionService.getCollectionsByCategory(categoryId);
    }
}
