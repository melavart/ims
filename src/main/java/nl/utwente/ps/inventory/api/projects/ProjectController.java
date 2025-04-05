package nl.utwente.ps.inventory.api.projects;

import nl.utwente.ps.inventory.api.damage.DamageService;
import nl.utwente.ps.inventory.api.damage.ItemDamageDTO;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    /**
     * API endpoint that deals with CRUD operations on projects of Pervasive Systems
     */
    private final ProjectService projectService;

    /**
     * Constructor for projects controller
     * @param projectService service that does the CRUD operations
     */
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * Gets the list of all damage reports.
     *
     * @return list of all damage reports
     */
    @GetMapping("/")
    List<ProjectDTO> getAllDamageReports() {
        return projectService.getAllProjects();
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
    public ItemDamageDTO createDamageReport(@RequestBody ItemDamageDTO damageReport) {
        return damageService.createDamageReport(damageReport);
    }

    /**
     * Gets a damage report by its identifier
     *
     * @param reportId the identifier of the collection
     * @return the collection associated with the identifier
     */
    @GetMapping("/{reportId}")
    public ItemDamageDTO getDamageReport(@PathVariable Integer reportId){
        return damageService.getDamageReportById(reportId);
    }

    /**
     * Deletes a collection by its identifier
     *
     * @param reportId the identifier of the collection
     */
    @Transactional
    @DeleteMapping("/{reportId}")
    public void deleteDamageReport(@PathVariable Integer reportId) {
        damageService.deleteDamageReport(reportId);
    }

}

