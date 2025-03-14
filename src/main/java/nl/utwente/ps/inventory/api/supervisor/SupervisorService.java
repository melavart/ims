package nl.utwente.ps.inventory.api.supervisor;

import nl.utwente.ps.inventory.api.exception.SupervisorNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.Supervisor;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.mappers.SupervisorMapper;
import nl.utwente.ps.inventory.repository.SupervisorRepository;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupervisorService {

    private final SupervisorRepository supervisorRepository;
    private final SupervisorMapper supervisorMapper;
    private final UserRepository userRepository;

    public SupervisorService(SupervisorRepository supervisorRepository, SupervisorMapper supervisorMapper,  UserRepository userRepository) {
        this.supervisorRepository = supervisorRepository;
        this.supervisorMapper = supervisorMapper;
        this.userRepository = userRepository;
    }

    public List<SupervisorDTO> findSupervisorsByUser(UserDTO userDTO) {
        User user = userRepository.findById(userDTO.getId()).orElseThrow(() -> new UserNotFoundException(userDTO.getId()));
        return supervisorMapper.toDTOList(supervisorRepository.findByUser(user));
    }

    public SupervisorDTO createSupervisor(UserDTO guestDTO, UserDTO employeeDTO) {
        User guest = userRepository.findById(guestDTO.getId()).orElseThrow(() -> new UserNotFoundException(guestDTO.getId()));
        User employee = userRepository.findById(employeeDTO.getId()).orElseThrow(() -> new UserNotFoundException(employeeDTO.getId()));
        Supervisor supervisor = new Supervisor(null, guest, employee, ResponseStatus.PENDING, null);
        return supervisorMapper.toDTO(supervisorRepository.save(supervisor));
    }

    public SupervisorDTO findSupervisorById(Integer id) {
        return supervisorMapper.toDTO(supervisorRepository.findById(id).orElseThrow(() -> new SupervisorNotFoundException(id)));
    }

    @Transactional
    public void deleteSupervisor(SupervisorDTO supervisorDTO) {
        Supervisor supervisor = supervisorMapper.toEntity(supervisorDTO);
        supervisorRepository.delete(supervisor);
    }

    public List<SupervisorDTO> findSupervisorRequests(UserDTO supervisorDTO) {
        User supervisor = userRepository.findById(supervisorDTO.getId()).orElseThrow(() -> new UserNotFoundException(supervisorDTO.getId()));
        return supervisorMapper.toDTOList(supervisorRepository.findBySupervisorAndStatus(supervisor, ResponseStatus.PENDING));
    }

    public SupervisorDTO updateSupervisorStatus(Integer guestId, UserDTO employeeDTO, ResponseStatus newStatus) {
        User guest = userRepository.findById(guestId).orElseThrow(() -> new UserNotFoundException(guestId));
        User employee = userRepository.findById(employeeDTO.getId()).orElseThrow(() -> new UserNotFoundException(employeeDTO.getId()));

        return supervisorRepository.findByUserAndSupervisor(guest, employee)
                .map(supervisor -> {
                    supervisor.setStatus(newStatus);
                    return supervisorMapper.toDTO(supervisorRepository.save(supervisor));
                })
                .orElseThrow(() -> new SupervisorNotFoundException("The supervisor request does not exist"));
    }

}
