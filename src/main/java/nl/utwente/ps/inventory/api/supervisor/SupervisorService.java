package nl.utwente.ps.inventory.api.supervisor;

import nl.utwente.ps.inventory.api.exception.InvalidCredentialsException;
import nl.utwente.ps.inventory.api.exception.SupervisorAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.SupervisorNotFoundException;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.SupervisorMapper;
import nl.utwente.ps.inventory.mappers.UserMapper;
import nl.utwente.ps.inventory.repository.SupervisorRepository;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupervisorService {

    private final SupervisorRepository supervisorRepository;
    private final SupervisorMapper supervisorMapper;
    private final UserService userService;
    private final UserMapper userMapper;

    public SupervisorService(SupervisorRepository supervisorRepository, SupervisorMapper supervisorMapper, UserService userService, UserMapper userMapper) {
        this.supervisorRepository = supervisorRepository;
        this.supervisorMapper = supervisorMapper;
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @Transactional
    public List<SupervisorDTO> findSupervisorsByGuest(Integer guestId) {
        if (guestId == null) {
            throw new SupervisorNotFoundException("Invalid id");
        }
        User guest = userMapper.toEntity(userService.findUserById(guestId));
        return supervisorMapper.toDTOList(supervisorRepository.findByGuest(guest));
    }

    @Transactional
    public List<SupervisorDTO> findSupervisorsByEmployee(Integer employeeId) {
        if (employeeId == null) {
            throw new SupervisorNotFoundException("Invalid id");
        }
        User employee = userMapper.toEntity(userService.findUserById(employeeId));
        return supervisorMapper.toDTOList(supervisorRepository.findByEmployee(employee));
    }

    @Transactional
    public SupervisorDTO findSupervisorByGuestAndEmployee(Integer guestId, Integer employeeId) {
        User guest = userMapper.toEntity(userService.findUserById(guestId));
        User employee = userMapper.toEntity(userService.findUserById(employeeId));
        if (!guest.getRole().equals(Role.GUEST) || employee.getRole().equals(Role.GUEST)) {
            throw new InvalidCredentialsException("The other user does not have the required role");
        }

        Supervisor supervisor = supervisorRepository.findByGuestAndEmployee(guest, employee)
                .orElseThrow(() -> new SupervisorNotFoundException("the supervision does not exist"));

        return supervisorMapper.toDTO(supervisor);
    }

    @Transactional
    public SupervisorDTO createSupervisor(Integer guestId, Integer employeeId, boolean byEmployee) {
        User guest = userMapper.toEntity(userService.findUserById(guestId));
        User employee = userMapper.toEntity(userService.findUserById(employeeId));
        if (!guest.getRole().equals(Role.GUEST) || employee.getRole().equals(Role.GUEST)) {
            throw new InvalidCredentialsException("The other user does not have the required role");
        }

        // Check if this employee already supervises the guest
        if (supervisorRepository.existsByGuestAndEmployee(guest, employee)) {
            throw new SupervisorAlreadyExistsException("The supervision already exists, or a request is already send");
        }

        ResponseStatus status = byEmployee ? ResponseStatus.APPROVED : ResponseStatus.PENDING;

        Long requestDate = UnixTime.getCurrentTime();
        Long responseDate = byEmployee ? requestDate : null;

        Supervisor supervisor = new Supervisor(new SupervisorId(guestId, employeeId), guest, employee, status, requestDate, responseDate);
        return supervisorMapper.toDTO(supervisorRepository.save(supervisor));
    }

    @Transactional
    public void deleteSupervisor(SupervisorDTO supervisorDTO) {
        supervisorRepository.delete(supervisorMapper.toEntity(supervisorDTO));
    }

    @Transactional
    public List<SupervisorDTO> findSupervisorRequests(Integer employeeId) {
        User employee = userMapper.toEntity(userService.findUserById(employeeId));
        return supervisorMapper.toDTOList(supervisorRepository.findByEmployeeAndStatus(employee, ResponseStatus.PENDING));
    }

    @Transactional
    public SupervisorDTO updateSupervisorStatus(SupervisorDTO supervisorDTO, boolean isApproved) {
        Supervisor supervisor = supervisorMapper.toEntity(supervisorDTO);
        ResponseStatus status = isApproved ? ResponseStatus.APPROVED : ResponseStatus.REJECTED;

        supervisor.setStatus(status);
        supervisor.setResponseDate(UnixTime.getCurrentTime());

        return supervisorMapper.toDTO(supervisorRepository.save(supervisor));
    }

}
