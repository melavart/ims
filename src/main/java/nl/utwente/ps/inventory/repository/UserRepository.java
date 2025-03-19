package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.database.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    List<User> findByRole(Role role);

    Optional<User> findByEmailAndPassword(String email, String password);

    boolean existsByEmail(String email);
}
