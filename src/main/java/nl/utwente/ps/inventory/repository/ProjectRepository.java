package nl.utwente.ps.inventory.repository;

import nl.utwente.ps.inventory.database.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Integer> {
    boolean existsByName(String name);
}
