package it.unibo.mvc;

import java.io.FileNotFoundException;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;

/**
 * This utility class implements some methos to read Configuration from a file.
 */
public final class ConfigReader {
    private static final String CONFIG_FILE = "config.yml";

    private ConfigReader() {
    }

    /**
     * This method create a configuration memorized in a default file.
     *
     * @return The configuration memorized in YAML resources file
     * @throws FileNotFoundException if the config file is not found in the resources
     * @throws IOException if some sort of IO problem is occourred
     */
    public static Configuration readYAMLConfigurationInResources() throws IOException {
        final YAMLMapper yamlReader = new YAMLMapper(new YAMLFactory());
        final Configuration.Builder configBuilder = new Configuration.Builder();
        try (FileInputStream configFileReader = new FileInputStream(Path.of("src", "main", "resources", CONFIG_FILE).toFile())) {
            final JsonNode dataNode = yamlReader.readTree(configFileReader);
            configBuilder
                .withMin(dataNode.get("minimum").asInt())
                .withMax(dataNode.get("maximum").asInt())
                .withAttempts(dataNode.get("attempts").asInt());
        }
        return configBuilder.build();
    }
}
