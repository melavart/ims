package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.Supervisor;
import nl.utwente.ps.inventory.database.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupervisorRepository extends JpaRepository<Supervisor, Integer> {
    List<Supervisor> findByUser(User user);

    List<Supervisor> findBySupervisor(User supervisor);

    List<Supervisor> findBySupervisorAndStatus(User supervisor, ResponseStatus responseStatus);

    Optional<Supervisor> findByUserAndSupervisor(User guest, User employee);

    boolean existsByUserAndSupervisor(User guest, User employee);
}
