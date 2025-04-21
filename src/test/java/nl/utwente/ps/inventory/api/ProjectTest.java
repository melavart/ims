package nl.utwente.ps.inventory.api;

import nl.utwente.ps.inventory.api.exception.ProjectAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.ProjectNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.api.projects.CreateProjectDTO;
import nl.utwente.ps.inventory.api.projects.ProjectDTO;
import nl.utwente.ps.inventory.api.projects.ProjectService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.database.Project;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.mappers.ProjectMapper;
import nl.utwente.ps.inventory.mappers.UserMapper;
import nl.utwente.ps.inventory.utils.ApiUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ProjectTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ApiUtils apiUtils;

    @Autowired
    private ProjectMapper projectMapper;
    @Autowired
    private UserMapper userMapper;

    @Test
    void testMapping(){
        UserDTO contactPerson = apiUtils.createUser(Role.ADMIN);
        ProjectDTO dto = apiUtils.createProjectDTO("Test Project", contactPerson);
        Project project = apiUtils.createProjectEntity("Test Project",userMapper.toEntity(contactPerson));
        assertEquals(dto, projectMapper.projectToProjectDTO(project));
        assertEquals(project, projectMapper.projectDTOToProject(dto));
    }

    @BeforeEach
    void deleteAll(){
        projectService.deleteAllProjects();
    }

    @Test
    void testCreateProject(){
        UserDTO contactPerson = apiUtils.createUser(Role.ADMIN);
        ProjectDTO project = apiUtils.createProjectDTO("Test Project", contactPerson);
        CreateProjectDTO createProjectDTO = new CreateProjectDTO(project.getId(), project.getName(), project.getStartDate(), project.getEndDate(),contactPerson.getId());
        ProjectDTO createdProject = projectService.createProject(createProjectDTO);
        assertTrue(projectService.existsProjectById(createdProject.getId()));
        assertEquals(createdProject.getName(), project.getName());
        assertEquals(createdProject.getStartDate(), project.getStartDate());
        assertEquals(createdProject.getEndDate(), project.getEndDate());
        assertEquals(createdProject.getContactPerson(), contactPerson);
        assertEquals(createdProject, projectService.getProjectById(createdProject.getId()));
        assertThrows(ProjectAlreadyExistsException.class, () -> projectService.createProject(createProjectDTO));
    }
    @Test
    void testCreateProjectWithNonExistingUser(){
        UserDTO contactPerson = new UserDTO(null, Role.ADMIN, "Some name", "Some last name", "M@yahoo.com", "m300203");
        ProjectDTO project = apiUtils.createProjectDTO("", contactPerson);
        CreateProjectDTO create = new CreateProjectDTO(project.getId(), project.getName(), project.getStartDate(), project.getEndDate(),contactPerson.getId());
        assertThrows(UserNotFoundException.class, () -> projectService.createProject(create));
    }
    @Test
    void testAllProjects(){
        UserDTO user1 = apiUtils.createUser(Role.ADMIN);
        UserDTO user2 = apiUtils.createUser(Role.ADMIN);
        UserDTO user3 = apiUtils.createUser(Role.ADMIN);
        ProjectDTO project1 = apiUtils.createProjectDTO("Project 1", user1);
        ProjectDTO project2 = apiUtils.createProjectDTO("Project 2", user2);
        ProjectDTO project3 = apiUtils.createProjectDTO("Project 3", user3);

        CreateProjectDTO create1 = new CreateProjectDTO(project1.getId(), project1.getName(), project1.getStartDate(), project1.getEndDate(),user1.getId());
        CreateProjectDTO create2 = new CreateProjectDTO(project2.getId(), project2.getName(), project2.getStartDate(), project2.getEndDate(),user2.getId());
        CreateProjectDTO create3 = new CreateProjectDTO(project3.getId(), project3.getName(), project3.getStartDate(), project3.getEndDate(),user3.getId());
        project1 = projectService.createProject(create1);
        project2 = projectService.createProject(create2);
        project3 = projectService.createProject(create3);

        List<ProjectDTO> list = List.of(project1, project2, project3);
        assertEquals(list, projectService.getAllProjects());

    }
    @Test
    void testUpdateProject(){
        UserDTO user1 = apiUtils.createUser(Role.ADMIN);
        UserDTO user2 = apiUtils.createUser(Role.ADMIN);

        ProjectDTO project1 = apiUtils.createProjectDTO("Project 1", user1);
        ProjectDTO project2 = apiUtils.createProjectDTO("Project 2", user2);

        CreateProjectDTO create1 = new CreateProjectDTO(project1.getId(), project1.getName(), project1.getStartDate(), project1.getEndDate(), user1.getId());
        project1 = projectService.createProject(create1);

        assertEquals(project1, projectService.getProjectById(project1.getId()));
        projectService.updateProject(project1.getId(), project2);
        project2.setId(project1.getId());
        assertNotEquals(project1, projectService.getProjectById(project1.getId()));
        assertEquals(project2, projectService.getProjectById(project1.getId()));
    }

    @Test
    void testDeleteProject(){
        UserDTO user1 = apiUtils.createUser(Role.ADMIN);
        ProjectDTO project1 = apiUtils.createProjectDTO("Project 1", user1);
        CreateProjectDTO create1 = new CreateProjectDTO(project1.getId(), project1.getName(), project1.getStartDate(), project1.getEndDate(), user1.getId());
        project1 = projectService.createProject(create1);
        assertEquals(project1, projectService.getProjectById(project1.getId()));
        projectService.deleteProject(project1.getId());
        ProjectDTO finalProject = project1;
        assertThrows(ProjectNotFoundException.class, () -> projectService.getProjectById(finalProject.getId()));

    }


}
