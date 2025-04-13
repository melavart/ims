package nl.utwente.ps.inventory.api.projects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import nl.utwente.ps.inventory.api.damage.ItemDamageDTO;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
    List<ProjectDTO> getAllProjects() {
        return projectService.getAllProjects();
    }

    /**
     * Creates a new project for Pervasive Systems
     *
     * @param project the damage report to be added to the database
     * @return the damage report that is created
     */
    @Transactional
    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('Employee')")
    public ProjectDTO createProject(@Valid @RequestBody CreateProjectDTO project) {
        return projectService.createProject(project);
    }

    /**
     * Gets a damage report by its identifier
     *
     * @param projectId the identifier of the collection
     * @return the collection associated with the identifier
     */
    @GetMapping("/{projectId}")
    public ProjectDTO getProject(@Positive  @PathVariable Integer projectId){
        return projectService.getProjectById(projectId);
    }

    /**
     * Deletes a collection by its identifier
     *
     * @param projectId the identifier of the collection
     */
    @Transactional
    @DeleteMapping("/{projectId}")
    @PreAuthorize("hasAuthority('Employee')")
    public void deleteProject(@Positive @PathVariable Integer projectId) {
        projectService.deleteProject(projectId);
    }

}

