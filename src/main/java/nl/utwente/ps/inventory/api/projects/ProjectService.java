package nl.utwente.ps.inventory.api.projects;

import nl.utwente.ps.inventory.api.collection.BaseCollectionDTO;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.exception.ProjectAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.ProjectNotFoundException;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.Project;
import nl.utwente.ps.inventory.mappers.ProjectMapper;
import nl.utwente.ps.inventory.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    public ProjectService(ProjectRepository projectRepository, ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.projectMapper = projectMapper;
    }

    public List<ProjectDTO> getAllProjects() {
        return projectMapper.projectsToProjectDTOs(projectRepository.findAll());
    }

    public ProjectDTO getProjectById(Integer projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        return projectMapper.projectToProjectDTO(project.orElseThrow(() -> new ProjectNotFoundException(projectId)));
    }

    public ProjectDTO createProject(ProjectDTO projectDTO) {

    }

    public ProjectDTO updateProject(ProjectDTO projectDTO) {
    }
    public void deleteProject(Integer projectId) {}
}