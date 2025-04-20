package nl.utwente.ps.inventory.api.projects;

import nl.utwente.ps.inventory.api.exception.ProjectAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.ProjectNotFoundException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.Project;
import nl.utwente.ps.inventory.mappers.ProjectMapper;
import nl.utwente.ps.inventory.repository.ProjectRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final UserService userService;

    public ProjectService(ProjectRepository projectRepository, ProjectMapper projectMapper, @Lazy UserService userService) {
        this.projectRepository = projectRepository;
        this.projectMapper = projectMapper;
        this.userService = userService;
    }

    public List<ProjectDTO> getAllProjects() {
        return projectMapper.projectsToProjectDTOs(projectRepository.findAll());
    }

    public ProjectDTO getProjectById(Integer projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        return projectMapper.projectToProjectDTO(project.orElseThrow(() -> new ProjectNotFoundException(projectId)));
    }

    public ProjectDTO createProject(CreateProjectDTO createProjectDTO) {
        if (projectRepository.existsByName(createProjectDTO.getName())) {
            throw new ProjectAlreadyExistsException(createProjectDTO.getName());
        }
        ProjectDTO dto = projectMapper.createProjectDTOToProjectDTO(createProjectDTO);
        UserDTO contactPerson = userService.findUserById(createProjectDTO.getContactPersonId());
        dto.setContactPerson(contactPerson);
        Project project = projectMapper.projectDTOToProject(dto);
        projectRepository.save(project);
        return projectMapper.projectToProjectDTO(project);
    }

    public ProjectDTO updateProject(Integer projectId, ProjectDTO projectDTO) {
        ProjectDTO project = getProjectById(projectId);
        project.setName(projectDTO.getName());
        project.setStartDate(projectDTO.getStartDate());
        project.setContactPerson(projectDTO.getContactPerson());
        project.setEndDate(projectDTO.getEndDate());
        projectRepository.save(projectMapper.projectDTOToProject(project));
        return project;
    }

    public void deleteProject(Integer projectId) {
        projectRepository.deleteById(projectId);
    }

    public boolean existsProjectByName(String name) {
        return projectRepository.existsByName(name);
    }

    public boolean existsProjectById(Integer projectId) {
        return projectRepository.existsById(projectId);
    }
}