package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Supervisor;
import nl.utwente.ps.inventory.database.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SupervisorRepository extends JpaRepository<Supervisor, Integer> {
    Optional<Supervisor> findByUser(User user);
}
