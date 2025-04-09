package nl.utwente.ps.inventory.api.supervisor;

import nl.utwente.ps.inventory.api.exception.SupervisorAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.SupervisorNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.Supervisor;
import nl.utwente.ps.inventory.database.SupervisorId;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.mappers.SupervisorMapper;
import nl.utwente.ps.inventory.repository.SupervisorRepository;
import nl.utwente.ps.inventory.repository.UserRepository;
import nl.utwente.ps.inventory.utils.UnixTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Service
public class SupervisorService {

    private final SupervisorRepository supervisorRepository;
    private final SupervisorMapper supervisorMapper;
    private final UserRepository userRepository;

    public SupervisorService(SupervisorRepository supervisorRepository, SupervisorMapper supervisorMapper, UserRepository userRepository) {
        this.supervisorRepository = supervisorRepository;
        this.supervisorMapper = supervisorMapper;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<SupervisorDTO> findSupervisorsByGuest(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        return supervisorMapper.toDTOList(supervisorRepository.findByGuest(user));
    }

    @Transactional
    public List<SupervisorDTO> findSupervisorsByEmployee(Integer employeeId) {
        User supervisor = userRepository.findById(employeeId).orElseThrow(() -> new UserNotFoundException(employeeId));
        return supervisorMapper.toDTOList(supervisorRepository.findByEmployee(supervisor));
    }

    @Transactional
    public SupervisorDTO findSupervisorByGuestAndEmployee(Integer guestId, Integer employeeId) {
        User guest = userRepository.findById(guestId).orElseThrow(() -> new UserNotFoundException(guestId));
        User employee = userRepository.findById(employeeId).orElseThrow(() -> new UserNotFoundException(employeeId));

        Supervisor supervisor = supervisorRepository.findByGuestAndEmployee(guest, employee)
                .orElseThrow(() -> new SupervisorNotFoundException("the supervision does not exist"));

        return supervisorMapper.toDTO(supervisor);
    }

    @Transactional
    public SupervisorDTO createSupervisor(Integer guestId, Integer employeeId, boolean byEmployee) {
        User guest = userRepository.findById(guestId).orElseThrow(() -> new UserNotFoundException(guestId));
        User employee = userRepository.findById(employeeId).orElseThrow(() -> new UserNotFoundException(employeeId));

        // Check if this employee already supervises the user
        if (supervisorRepository.existsByGuestAndEmployee(guest, employee)) {
            throw new SupervisorAlreadyExistsException("The supervision already exists");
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

    public List<SupervisorDTO> findSupervisorRequests(Integer employeeId) {
        User employee = userRepository.findById(employeeId).orElseThrow(() -> new UserNotFoundException(employeeId));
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
