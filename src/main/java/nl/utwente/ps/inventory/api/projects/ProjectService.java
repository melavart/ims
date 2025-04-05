package nl.utwente.ps.inventory.api.projects;

import nl.utwente.ps.inventory.mappers.ProjectMapper;
import nl.utwente.ps.inventory.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;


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
}
