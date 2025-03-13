package nl.utwente.ps.inventory.api.supervisor;

import nl.utwente.ps.inventory.api.user.UserDTO;
import org.springframework.http.HttpStatus;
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
    List<SupervisorDTO> getAllSupervisor() {
        //TODO get this user via header context
        UserDTO user = null;

        return supervisorService.findSupervisorsByUser(user);
    }

    @PostMapping("/user")
    @ResponseStatus(HttpStatus.CREATED)
    SupervisorDTO newSupervisor(UserDTO supervisorBody) {
        //TODO get this user via header context
        UserDTO user = null;
        return supervisorService.createSupervisor(user, supervisorBody);
    }

    @DeleteMapping("/user/{supervisorId}")
    void deleteSupervisor(@PathVariable Integer supervisorId) {
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorById(supervisorId);
        supervisorService.deleteSupervisor(supervisorDTO);
    }

}
