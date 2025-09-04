package ai.podcastle.configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

import static ai.podcastle.configuration.CryptoUtil.decrypt;

public class Configuration {
    private static final String ENV = System.getProperty("ENV", "prod").toLowerCase();
    private static final String COMMON_PROPERTY_FILE = "common.properties";
    private static final String PROD_PROPERTY_FILE = "prod.properties";
    private static final String DEV_QA_PROPERTY_FILE = "dev.qa.properties";
    private static final String BASE_PROPERTY_FILE_PATH = "src/main/java/properties/";
    private static final Properties properties = new Properties();

    static {
        loadPropertyFiles(ENV);
    }

    private static void loadPropertyFiles(String fileName) {
        try {
            properties.load(Files.newInputStream(Paths.get(BASE_PROPERTY_FILE_PATH + COMMON_PROPERTY_FILE)));
            if (fileName.equals("dev.qa")) {
                properties.load(Files.newInputStream(Paths.get(BASE_PROPERTY_FILE_PATH + DEV_QA_PROPERTY_FILE)));
            } else if (fileName.equals("prod")) {
                properties.load(Files.newInputStream(Paths.get(BASE_PROPERTY_FILE_PATH + PROD_PROPERTY_FILE)));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load property file " + fileName);
        }
    }

    public static String getBaseUrl() {
        return properties.getProperty("base.url");
    }

    public static String getApiKey() {
        return decrypt(properties.getProperty("api.key"));
    }
}
