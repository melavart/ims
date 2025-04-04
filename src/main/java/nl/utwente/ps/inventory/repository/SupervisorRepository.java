package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.ResponseStatus;
import nl.utwente.ps.inventory.database.Supervisor;
import nl.utwente.ps.inventory.database.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupervisorRepository extends JpaRepository<Supervisor, Integer> {
    List<Supervisor> findByGuest(User guest);

    List<Supervisor> findByEmployee(User employee);

    List<Supervisor> findByEmployeeAndStatus(User employee, ResponseStatus responseStatus);

    Optional<Supervisor> findByGuestAndEmployee(User guest, User employee);

    boolean existsByGuestAndEmployee(User guest, User employee);
}
