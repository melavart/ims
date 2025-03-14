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
    List<SupervisorDTO> getAllSupervisors(@RequestHeader("id") Integer userId) {
        return supervisorService.findSupervisorsByUser(userId);
    }

    @PostMapping("/user")
    @ResponseStatus(HttpStatus.CREATED)
    SupervisorDTO newSupervisor(@RequestHeader("id") Integer userId, @RequestBody UserDTO supervisorBody) {
        return supervisorService.createSupervisor(userId, supervisorBody.getId());
    }

    @GetMapping("/user/{employeeId}")
    SupervisorDTO getSupervisorGuest(@RequestHeader("id") Integer userId, @PathVariable Integer employeeId) {
        return supervisorService.findSupervisorByUserAndSupervisor(userId, employeeId);
    }

    @DeleteMapping("/user/{employeeId}")
    void deleteSupervisor(@RequestHeader("id") Integer userId, @PathVariable Integer employeeId) {
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByUserAndSupervisor(userId, employeeId);
        supervisorService.deleteSupervisor(supervisorDTO);
    }

    @GetMapping("/employee")
    List<SupervisorDTO> getAllSupervised(@RequestHeader("id") Integer userId) {
        return supervisorService.findSupervisorsBySupervisor(userId);
    }

    @PostMapping("/employee")
    @ResponseStatus(value = HttpStatus.CREATED)
    SupervisorDTO newSupervised(@RequestHeader("id") Integer userId, @RequestBody UserDTO guestBody) {
        return supervisorService.createSupervisor(guestBody.getId(), userId);
    }

    @GetMapping("/employee/{guestId}")
    SupervisorDTO getSupervisorEmployee(@RequestHeader("id") Integer userId, @PathVariable Integer guestId) {
        return supervisorService.findSupervisorByUserAndSupervisor(guestId, userId);
    }

    @DeleteMapping("/employee/{guestId}")
    void deleteSupervised(@RequestHeader("id") Integer userId, @PathVariable Integer guestId) {
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByUserAndSupervisor(guestId, userId);
        supervisorService.deleteSupervisor(supervisorDTO);
    }

    @GetMapping("/employee/request")
    List<SupervisorDTO> getAllSupervisorRequests(@RequestHeader("id") Integer userId) {
        return supervisorService.findSupervisorRequests(userId);
    }

    @PutMapping("/employee/request/{guestId}/approve")
    SupervisorDTO approveSupervisorRequest(@RequestHeader("id") Integer userId, @PathVariable Integer guestId) {
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByUserAndSupervisor(guestId, userId);
        return supervisorService.updateSupervisorStatus(supervisorDTO,  nl.utwente.ps.inventory.database.ResponseStatus.APPROVED);
    }

    @PutMapping("/employee/request/{guestId}/deny")
    SupervisorDTO denySupervisorRequest(@RequestHeader("id") Integer userId, @PathVariable Integer guestId) {
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByUserAndSupervisor(guestId, userId);
        return supervisorService.updateSupervisorStatus(supervisorDTO, nl.utwente.ps.inventory.database.ResponseStatus.REJECTED);
    }

}
