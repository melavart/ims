package nl.utwente.ps.inventory.config;

import nl.utwente.ps.inventory.InventoryApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.lang.NonNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class ConfigInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final Logger logger = LoggerFactory.getLogger(ConfigInitializer.class);

    private static final String CONFIG_PATH = "config/";
    @SuppressWarnings("java:S1075")
    private static final String CONFIG_TEMPLATE_PATH = "config/";
    private static final String TEMPLATE_SUFFIX = ".template";

    /**
     * Check if all config files are present in the given config path
     *
     * @param configPath the config path where all config files should be
     */
    private static void createConfigFilesFromTemplates(Path configPath) {
        InputStream indexStream = InventoryApplication.class.getClassLoader().getResourceAsStream("config/config.index");
        if (indexStream == null) {
            throw new ConfigException("Missing config index file.");
        }
        List<String> configFiles;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(indexStream))) {
            configFiles = reader.lines().toList();
        } catch (IOException e) {
            throw new ConfigException("Something went wrong while reading the config index file: " + e.getMessage());
        }

        boolean created = false;
        logger.info("Checking for missing config files...");
        for (String templateFile : configFiles) {
            if (createConfigTemplate(configPath, templateFile)) created = true;
        }

        if (created) {
            logger.info("New config files have been created.");
            logger.warn("Change the config credentials before running the application.");
            throw new ConfigException("Change the credentials in the new config files created at: " + configPath.toAbsolutePath());
        }
    }

    /**
     * Checks if the given template is inside the config folder,
     * and copies the template to the folder if it isn't there
     *
     * @param configPath       the path to the config
     * @param templateFileName the template file name
     * @return if a new config file has been created
     */
    private static boolean createConfigTemplate(Path configPath, String templateFileName) {

        if (!templateFileName.endsWith(TEMPLATE_SUFFIX)) {
            return false;
        }

        String targetFileName = templateFileName.substring(0, templateFileName.length() - TEMPLATE_SUFFIX.length());
        Path filePath = configPath.resolve(targetFileName);

        if (!Files.exists(filePath)) {
            logger.info("Config file '{}' not found. Copying...", templateFileName);

            try (InputStream inputStream = ConfigInitializer.class.getClassLoader().getResourceAsStream(CONFIG_TEMPLATE_PATH + templateFileName)) {
                if (inputStream == null) throw new ConfigException("Template file missing in JAR: " + templateFileName);

                // copy the file
                Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new ConfigException("Something went wrong while copying " + templateFileName + ": " + e.getMessage());
            }
            logger.info("Successfully created config file '{}' at: {}", templateFileName, filePath.toAbsolutePath().toUri());
            return true;
        }

        return false;
    }


    @Override
    public void initialize(@NonNull ConfigurableApplicationContext applicationContext) {
        Path configPath = Paths.get(CONFIG_PATH);

        // check if the config directory exists, otherwise create it
        if (!Files.exists(configPath)) {
            logger.info("Creating config directory...");
            boolean res = configPath.toFile().mkdirs();
            if (!res) {
                throw new ConfigException("Could not create the config directory!");
            }
        }

        createConfigFilesFromTemplates(configPath);
    }
}
