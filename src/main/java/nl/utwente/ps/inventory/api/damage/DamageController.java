package nl.utwente.ps.inventory.api.damage;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API endpoint that deals with CRUD operations on damage reports
 */
@RestController
@RequestMapping("/api/damage")
public class DamageController {

    private final DamageService damageService;

    /**
     * Constructor for damage report controller
     *
     * @param damageService service that does the CRUD operations
     */
    public DamageController(DamageService damageService) {
        this.damageService = damageService;
    }

    /**
     * Gets the list of all damage reports.
     *
     * @return list of all damage reports
     */
    @GetMapping("/")
    List<ItemDamageDTO> getAllDamageReports() {
        return damageService.getAllDamageReports();
    }

    /**
     * Creates a new damage report
     *
     * @param damageReport the damage report to be added to the database
     * @return the damage report that is created
     */
    @Transactional
    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemDamageDTO createDamageReport(@Valid @RequestBody CreateItemDamageDTO damageReport) {
        return damageService.createDamageReport(damageReport);
    }

    /**
     * Gets a damage report by its identifier
     *
     * @param reportId the identifier of the collection
     * @return the collection associated with the identifier
     */
    @GetMapping("/{reportId}")
    public ItemDamageDTO getDamageReport(@PathVariable Integer reportId) {
        return damageService.getDamageReportById(reportId);
    }

    @GetMapping("/{collectionId}/{itemId}")
    public List<ItemDamageDTO> getDamageReportByItem(@PathVariable Integer collectionId, @PathVariable Integer itemId) {
        return damageService.getDamageReportsByItemId(collectionId, itemId);
    }

    /**
     * Deletes a collection by its identifier
     *
     * @param reportId the identifier of the collection
     */
    @Transactional
    @DeleteMapping("/{reportId}")
    @PreAuthorize("hasAuthority('Admin')")
    public void deleteDamageReport(@PathVariable Integer reportId) {
        damageService.deleteDamageReport(reportId);
    }

}
