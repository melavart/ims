package nl.utwente.ps.inventory.api.supervisor;

import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.middleware.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supervisor")
public class SupervisorController {

    private final SupervisorService supervisorService;
    private final JwtService jwtService;
    private final UserService userService;

    public SupervisorController(SupervisorService supervisorService, JwtService jwtService, UserService userService) {
        this.supervisorService = supervisorService;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @GetMapping("/user")
    List<SupervisorDTO> getAllSupervisors(@RequestHeader("Authorization") String token) {
        Integer userId = getUserIdFromToken(token);
        return supervisorService.findSupervisorsByUser(userId);
    }

    @PostMapping("/user")
    @ResponseStatus(HttpStatus.CREATED)
    SupervisorDTO newSupervisor(@RequestHeader("Authorization") String token, @RequestBody UserDTO supervisorBody) {
        Integer userId = getUserIdFromToken(token);
        return supervisorService.createSupervisor(userId, supervisorBody.getId(), false);
    }

    @GetMapping("/user/{employeeId}")
    SupervisorDTO getSupervisorGuest(@RequestHeader("Authorization") String token, @PathVariable Integer employeeId) {
        Integer userId = getUserIdFromToken(token);
        return supervisorService.findSupervisorByUserAndSupervisor(userId, employeeId);
    }

    @DeleteMapping("/user/{employeeId}")
    void deleteSupervisor(@RequestHeader("Authorization") String token, @PathVariable Integer employeeId) {
        Integer userId = getUserIdFromToken(token);
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByUserAndSupervisor(userId, employeeId);
        supervisorService.deleteSupervisor(supervisorDTO);
    }

    @GetMapping("/employee")
    List<SupervisorDTO> getAllSupervised(@RequestHeader("Authorization") String token) {
        Integer userId = getUserIdFromToken(token);
        return supervisorService.findSupervisorsBySupervisor(userId);
    }

    @PostMapping("/employee")
    @ResponseStatus(value = HttpStatus.CREATED)
    SupervisorDTO newSupervised(@RequestHeader("Authorization") String token, @RequestBody UserDTO guestBody) {
        Integer userId = getUserIdFromToken(token);
        return supervisorService.createSupervisor(guestBody.getId(), userId, true);
    }

    @GetMapping("/employee/{guestId}")
    SupervisorDTO getSupervisorEmployee(@RequestHeader("Authorization") String token, @PathVariable Integer guestId) {
        Integer userId = getUserIdFromToken(token);
        return supervisorService.findSupervisorByUserAndSupervisor(guestId, userId);
    }

    @DeleteMapping("/employee/{guestId}")
    void deleteSupervised(@RequestHeader("Authorization") String token, @PathVariable Integer guestId) {
        Integer userId = getUserIdFromToken(token);
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByUserAndSupervisor(guestId, userId);
        supervisorService.deleteSupervisor(supervisorDTO);
    }

    @GetMapping("/employee/request")
    List<SupervisorDTO> getAllSupervisorRequests(@RequestHeader("Authorization") String token) {
        Integer userId = getUserIdFromToken(token);
        return supervisorService.findSupervisorRequests(userId);
    }

    @PutMapping("/employee/request/{guestId}/approve")
    SupervisorDTO approveSupervisorRequest(@RequestHeader("Authorization") String token, @PathVariable Integer guestId) {
        Integer userId = getUserIdFromToken(token);
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByUserAndSupervisor(guestId, userId);
        return supervisorService.updateSupervisorStatus(supervisorDTO, true);
    }

    @PutMapping("/employee/request/{guestId}/deny")
    SupervisorDTO denySupervisorRequest(@RequestHeader("Authorization") String token, @PathVariable Integer guestId) {
        Integer userId = getUserIdFromToken(token);
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByUserAndSupervisor(guestId, userId);
        return supervisorService.updateSupervisorStatus(supervisorDTO, false);
    }

    private Integer getUserIdFromToken(String token) {
        String email = jwtService.getEmailFromJWT(token);
        return userService.findUserByEmail(email).getId();
    }

}
