package nl.utwente.ps.inventory.api.filtering;

import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.itemvar.ItemVarDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collections/filter")
public class FilterCollectionController {

    private final FilterCollectionService advancedCollectionService;

   FilterCollectionController(FilterCollectionService advancedCollectionService) {
        this.advancedCollectionService = advancedCollectionService;
   }

    @GetMapping("/fullSearch")
    List<CollectionDTO> getAllCollectionsByKeyword(@RequestBody String keyword) {
        return advancedCollectionService.getCollectionsByKeywordSearch(keyword);
   }
    @GetMapping("/nameSearch")
    List<CollectionDTO> getAllCollectionsByName(@RequestBody String name) {
       return advancedCollectionService.getCollectionsByNameSearch(name);
    }
    @GetMapping
    List<CollectionDTO> getAllCollectionByVariable(@RequestBody ItemVarDTO variable) {
       return advancedCollectionService.getCollectionsByVariable(variable);
    }

    @GetMapping ("")



    @GetMapping("/{categoryId}")
    List<CollectionDTO> getAllCollectionsByCategory(@PathVariable Integer categoryId) {
       return advancedCollectionService.getCollectionsByCategory(categoryId);
    }
}
