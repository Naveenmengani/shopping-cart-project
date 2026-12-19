package com.tatastrive.shoppingcart;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConfigTest {
    @Test
    void defaultConfigurationUsesAnEnvironmentVariableForTheDatabasePassword() throws IOException {
        var config = new Properties();
        try (var input = Files.newInputStream(Path.of("src/main/resources/application.properties"))) {
            config.load(input);
        }
        // Do not print the configured value in public build logs.
        assertTrue("${DB_PASSWORD:}".equals(config.getProperty("spring.datasource.password")),
                "Keep the database password in DB_PASSWORD and leave its default empty.");
    }
}
