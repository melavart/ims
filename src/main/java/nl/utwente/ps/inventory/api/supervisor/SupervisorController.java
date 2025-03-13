package nl.utwente.ps.inventory.api.supervisor;

import nl.utwente.ps.inventory.api.user.UserDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supervisor")
public class SupervisorController {

    private final SupervisorService supervisorService;

    public SupervisorController(SupervisorService supervisorService) {
        this.supervisorService = supervisorService;
    }

    @GetMapping("/user")
    List<UserDTO> getAllSupervisor() {
        //TODO get this user via header context
        UserDTO user = null;

        return supervisorService.findSupervisorsByUser(user);
    }

    @PostMapping("/user")
    SupervisorDTO newSupervisor(UserDTO supervisorBody) {
        //TODO get this user via header context
        UserDTO user = null;
        return supervisorService.CreateSupervisor(user, supervisorBody);
    }

    @DeleteMapping("/user/{supervisorId}")
    void deleteSupervisor(@PathVariable Integer supervisorId) {
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorById(supervisorId);
        supervisorService.deleteSupervisor(supervisorDTO);
    }

}
