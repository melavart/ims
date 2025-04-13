package nl.utwente.ps.inventory.api.supervisor;

import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supervisor")
public class SupervisorController {

    private final SupervisorService supervisorService;
    private final UserService userService;
    private final EmailService emailService;

    private static final Logger logger = LoggerFactory.getLogger(SupervisorController.class);

    public SupervisorController(SupervisorService supervisorService, UserService userService, EmailService emailService) {
        this.supervisorService = supervisorService;
        this.userService = userService;
        this.emailService = emailService;
    }

    @GetMapping("/user")
    List<SupervisorDTO> getAllSupervisors() {
        Integer userId = userService.getUserIdFromSession();
        return supervisorService.findSupervisorsByGuest(userId);
    }

    @PostMapping("/user")
    @ResponseStatus(HttpStatus.CREATED)
    SupervisorDTO newSupervisor(@RequestBody UserDTO supervisorBody) {
        Integer userId = userService.getUserIdFromSession();
        SupervisorDTO supervisorDTO = supervisorService.createSupervisor(userId, supervisorBody.getId(), false);

        try {
            emailService.sendSupervisorRequested(supervisorDTO);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return supervisorDTO;
    }

    @GetMapping("/user/{employeeId}")
    SupervisorDTO getSupervisorGuest(@PathVariable Integer employeeId) {
        Integer userId = userService.getUserIdFromSession();
        return supervisorService.findSupervisorByGuestAndEmployee(userId, employeeId);
    }

    @DeleteMapping("/user/{employeeId}")
    void deleteSupervisor(@PathVariable Integer employeeId) {
        Integer userId = userService.getUserIdFromSession();
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByGuestAndEmployee(userId, employeeId);
        supervisorService.deleteSupervisor(supervisorDTO);

        try {
            emailService.sendSupervisorRemoved(userId, supervisorDTO);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @GetMapping("/employee")
    List<SupervisorDTO> getAllSupervised() {
        Integer userId = userService.getUserIdFromSession();
        return supervisorService.findSupervisorsByEmployee(userId);
    }

    @PostMapping("/employee")
    @ResponseStatus(value = HttpStatus.CREATED)
    SupervisorDTO newSupervised(@RequestBody UserDTO guestBody) {
        Integer userId = userService.getUserIdFromSession();
        SupervisorDTO supervisorDTO = supervisorService.createSupervisor(guestBody.getId(), userId, true);

        // by employee its directly approved, so send status change email
        try {
            emailService.sendSupervisorStatusChange(supervisorDTO);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return supervisorDTO;
    }


    @GetMapping("/employee/{guestId}")
    SupervisorDTO getSupervisorEmployee(@PathVariable Integer guestId) {
        Integer userId = userService.getUserIdFromSession();
        return supervisorService.findSupervisorByGuestAndEmployee(guestId, userId);
    }

    @DeleteMapping("/employee/{guestId}")
    void deleteSupervised(@PathVariable Integer guestId) {
        Integer userId = userService.getUserIdFromSession();
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByGuestAndEmployee(guestId, userId);
        supervisorService.deleteSupervisor(supervisorDTO);

        try {
            emailService.sendSupervisorRemoved(userId, supervisorDTO);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @GetMapping("/employee/request")
    List<SupervisorDTO> getAllSupervisorRequests() {
        Integer userId = userService.getUserIdFromSession();
        return supervisorService.findSupervisorRequests(userId);
    }

    @PutMapping("/employee/request/{guestId}/approve")
    SupervisorDTO approveSupervisorRequest(@PathVariable Integer guestId) {
        Integer userId = userService.getUserIdFromSession();
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByGuestAndEmployee(guestId, userId);
        supervisorDTO = supervisorService.updateSupervisorStatus(supervisorDTO, true);

        try {
            emailService.sendSupervisorStatusChange(supervisorDTO);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return supervisorDTO;
    }

    @PutMapping("/employee/request/{guestId}/deny")
    SupervisorDTO denySupervisorRequest(@PathVariable Integer guestId) {
        Integer userId = userService.getUserIdFromSession();
        SupervisorDTO supervisorDTO = supervisorService.findSupervisorByGuestAndEmployee(guestId, userId);
        supervisorDTO = supervisorService.updateSupervisorStatus(supervisorDTO, false);

        try {
            emailService.sendSupervisorStatusChange(supervisorDTO);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return supervisorDTO;
    }

}
