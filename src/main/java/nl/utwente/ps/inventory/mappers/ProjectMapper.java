package nl.utwente.ps.inventory.mappers;


import nl.utwente.ps.inventory.api.projects.CreateProjectDTO;
import nl.utwente.ps.inventory.api.projects.ProjectDTO;
import nl.utwente.ps.inventory.database.Project;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CollectionMapper.class, ItemMapper.class, CategoryMapper.class})

public interface ProjectMapper {
    ProjectDTO projectToProjectDTO(Project project);

    ProjectDTO createProjectDTOToProjectDTO(CreateProjectDTO createProjectDTO);

    CreateProjectDTO projectDTOToCreateProjectDTO(ProjectDTO projectDTO);

    Project projectDTOToProject(ProjectDTO projectDTO);

    List<ProjectDTO> projectsToProjectDTOs(List<Project> projects);

    List<Project> projectDTOsToProjects(List<ProjectDTO> projectDTOs);
}
