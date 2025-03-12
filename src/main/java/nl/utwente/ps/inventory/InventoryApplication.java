package nl.utwente.ps.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SpringBootApplication
@EnableJpaRepositories(basePackages = "nl.utwente.ps.inventory.repository")  // Explicitly tell Spring where to find repositories
@EntityScan(basePackages = "nl.utwente.ps.inventory.database")
public class InventoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
    }

    @RequestMapping("/api")
    String home() {
        return "Hello World";
    }

}
