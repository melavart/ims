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
    List<SupervisorDTO> getAllSupervisors() {
        //TODO get this user via header context
        UserDTO user = null;

        return supervisorService.findSupervisorsByUser(user);
    }

    @PostMapping("/user")
    @ResponseStatus(HttpStatus.CREATED)
    SupervisorDTO newSupervisor(@RequestBody UserDTO supervisorBody) {
        //TODO get this user via header context
        UserDTO user = null;
        return supervisorService.createSupervisor(user, supervisorBody);
    }

    @DeleteMapping("/user/{supervisorId}")
    void deleteSupervisor(@PathVariable Integer supervisorId) {
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorById(supervisorId);
        supervisorService.deleteSupervisor(supervisorDTO);
    }

    @GetMapping("/employee")
    List<SupervisorDTO> getAllSupervised() {
        //TODO get this supervisor via header context
        UserDTO supervisor = null;

        return supervisorService.findSupervisorsByUser(supervisor);
    }

    @PostMapping("/employee")
    @ResponseStatus(value = HttpStatus.CREATED)
    SupervisorDTO newSupervised(@RequestBody UserDTO guestBody) {
        //TODO get this user via header context
        UserDTO user = null;
        return supervisorService.createSupervisor(guestBody, user);
    }

    /*
    @DeleteMapping("/employee/{guestId}")
    void deleteSupervised(@PathVariable Integer guestId) {
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorById(guestId);
        supervisorService.deleteSupervisor(supervisorDTO);
    }
    */

    @GetMapping("/employee/request")
    List<SupervisorDTO> getAllSupervisorRequests() {
        //TODO get this user via header context
        UserDTO supervisor = null;

        return supervisorService.findSupervisorRequests(supervisor);
    }

    @PutMapping("/employee/request/{userId}/approve")
    SupervisorDTO approveSupervisorRequest(@PathVariable Integer userId) {
        //TODO get this user via header context
        UserDTO supervisor = null;

        return supervisorService.updateSupervisorStatus(userId, supervisor, nl.utwente.ps.inventory.database.ResponseStatus.APPROVED);
    }

    @PutMapping("/employee/request/{userId}/deny")
    SupervisorDTO denySupervisorRequest(@PathVariable Integer userId) {
        //TODO get this user via header context
        UserDTO supervisor = null;

        return supervisorService.updateSupervisorStatus(userId, supervisor, nl.utwente.ps.inventory.database.ResponseStatus.REJECTED);
    }

}
