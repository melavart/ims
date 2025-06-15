package nl.utwente.ps.inventory.mappers;


import nl.utwente.ps.inventory.api.projects.CreateProjectDTO;
import nl.utwente.ps.inventory.api.projects.ProjectDTO;
import nl.utwente.ps.inventory.database.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CollectionMapper.class, ItemMapper.class, CategoryMapper.class, UserMapper.class})

public interface ProjectMapper {
    ProjectDTO projectToProjectDTO(Project project);

    @Mapping(target = "contactPerson", ignore = true)
    ProjectDTO createProjectDTOToProjectDTO(CreateProjectDTO createProjectDTO);

    Project projectDTOToProject(ProjectDTO projectDTO);

    List<ProjectDTO> projectsToProjectDTOs(List<Project> projects);

}
