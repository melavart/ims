package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByPermissions(Integer permission);
}
