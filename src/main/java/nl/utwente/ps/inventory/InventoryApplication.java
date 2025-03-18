package nl.utwente.ps.inventory;

import nl.utwente.ps.inventory.config.ConfigException;
import nl.utwente.ps.inventory.config.ConfigInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

@RestController
@SpringBootApplication
@EnableJpaRepositories(basePackages = "nl.utwente.ps.inventory.repository")
@EntityScan(basePackages = "nl.utwente.ps.inventory.database")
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
