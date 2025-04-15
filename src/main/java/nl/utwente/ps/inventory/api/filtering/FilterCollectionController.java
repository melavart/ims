package nl.utwente.ps.inventory.api.filtering;

import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/collections/filter")
public class FilterCollectionController {

    private final FilterCollectionService filterCollectionService;

    FilterCollectionController(FilterCollectionService filterCollectionService) {
        this.filterCollectionService = filterCollectionService;
    }

    @PostMapping("/fullSearch")
    List<CollectionDTO> getAllCollectionsByKeyword(@RequestBody String keyword) {
        return filterCollectionService.getCollectionsByKeywordSearch(keyword);
    }

    @PostMapping("/criteria")
    List<CollectionDTO> getAllCollectionsByFields(@RequestBody CollectionSearchCriteriaDTO criteria) {
        return filterCollectionService.searchCollectionsByFields(criteria);
    }

    @PostMapping("/variables")
    Set<CollectionDTO> getAllCollectionByMultipleVariables(@RequestBody List<FilterVarDTO> variables) {
        return filterCollectionService.getCollectionsByMultipleVariables(variables);
    }

    @GetMapping("/{categoryId}")
    List<CollectionDTO> getAllCollectionsByCategory(@PathVariable Integer categoryId) {
        return filterCollectionService.getCollectionsByCategory(categoryId);
    }
}
