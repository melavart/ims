package nl.utwente.ps.inventory.config;

import nl.utwente.ps.inventory.InventoryApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.lang.NonNull;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

public class ConfigInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Value("${security.enabled:false}") // Reading the environment property to enable security if true
    private boolean securityEnabled;
    private static final Logger logger = LoggerFactory.getLogger(ConfigInitializer.class);

    private static final String CONFIG_PATH = "config/";
    @SuppressWarnings("java:S1075")
    private static final String CONFIG_TEMPLATE_PATH = "/config/";
    private static final String TEMPLATE_SUFFIX = ".template";

    /**
     * Check if all config files are present in the given config path
     *
     * @param configPath the config path where all config files should be
     */
    private static void createConfigFiles(Path configPath) {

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
                    logger.info("Successfully created config file '{}' at: {}", fileName, filePath.toAbsolutePath().toUri());
                }
            }
        }

        if (created) {
            logger.info("New config files have been created.");
            logger.warn("Change the config credentials before running the application.");
            throw new ConfigException("Change the credentials in the new config files created at: " + configPath.toAbsolutePath());
        }

    }


    @Override
    public void initialize(@NonNull ConfigurableApplicationContext applicationContext) {
        if (securityEnabled) {
            // Set the active profile to "security"
            applicationContext.getEnvironment().setActiveProfiles("security");
            logger.info("Security configuration is enabled.");
        } else {
            logger.info("Security configuration is disabled.");
        }
        Path configPath = Paths.get(CONFIG_PATH);

        // check if the config directory exists, otherwise create it
        if (!Files.exists(configPath)) {
            logger.info("Creating config directory...");
            boolean res = configPath.toFile().mkdirs();
            if (!res) {
                throw new ConfigException("Could not create the config directory!");
            }
        }

        createConfigFiles(configPath);
    }
}
