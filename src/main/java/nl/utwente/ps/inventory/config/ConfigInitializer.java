package nl.utwente.ps.inventory.config;

import nl.utwente.ps.inventory.InventoryApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

public class ConfigInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {


    private static final Logger logger = LoggerFactory.getLogger(ConfigInitializer.class);

    private static final String CONFIG_PATH = "config/";
    private static final String CONFIG_TEMPLATE_PATH = "/config/";
    private static final String TEMPLATE_SUFFIX = ".template";

    /**
     * Check if all config files are present in the given config path
     *
     * @param configPath the config path where all config files should be
     */
    private static void checkConfigFiles(Path configPath) {

        Path configTemplatePath;
        try {
            configTemplatePath = Path.of(new File(InventoryApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getPath() + CONFIG_TEMPLATE_PATH);
        } catch (URISyntaxException e) {
            throw new ConfigException("Something went wrong while searching the config templates: " + e.getMessage());
        }

        // there do not exist any config templates
        if (!Files.exists(configTemplatePath) || !configTemplatePath.toFile().isDirectory()) return;

        boolean created = false;
        logger.info("Checking for missing config files...");
        for (File file : Objects.requireNonNull(configTemplatePath.toFile().listFiles())) {
            String fileName = file.getName();
            if (fileName.endsWith(TEMPLATE_SUFFIX)) {
                // get the real file name
                fileName = fileName.substring(0, fileName.length() - TEMPLATE_SUFFIX.length());

                Path filePath = Paths.get(configPath.toString(), fileName);
                if (!Files.exists(filePath)) {
                    logger.info("Config file '{}' not found. Copying...", fileName);

                    try {
                        // copy the file
                        Files.copy(file.toPath(), filePath, StandardCopyOption.REPLACE_EXISTING);
                    } catch (IOException e) {
                        throw new ConfigException("Something went wrong while copying " + fileName + ": " + e.getMessage());
                    }
                    created = true;
                    logger.info("Successfully created config file '{}'.", fileName);
                }
            }
        }

        if (created) {
            logger.warn("New config files have been created. Fill in all the required fields before running the application");
        } else {
            logger.info("All config files are present");
        }

    }


    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {

        Path configPath = Paths.get(CONFIG_PATH);

        // check if the config directory exists, otherwise create it
        if (!Files.exists(configPath)) {
            logger.info("Creating config directory...");
            boolean res = configPath.toFile().mkdirs();
            if (!res) {
                throw new ConfigException("Could not create the config directory!");
            }
        }

        checkConfigFiles(configPath);
    }
}
