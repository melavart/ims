package nl.utwente.ps.inventory;

import nl.utwente.ps.inventory.config.ConfigInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SpringBootApplication
@EnableJpaRepositories(basePackages = "nl.utwente.ps.inventory.repository")
@EntityScan(basePackages = "nl.utwente.ps.inventory.database")
@EnableScheduling
@EnableAsync
public class InventoryApplication {


    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(InventoryApplication.class);
        app.addInitializers(new ConfigInitializer());
        app.run(args);
    }

    @RequestMapping("/api")
    String home() {
        return "Hello World";
    }


}
