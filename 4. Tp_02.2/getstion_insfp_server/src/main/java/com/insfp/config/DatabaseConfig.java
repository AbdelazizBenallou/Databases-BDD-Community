package com.insfp.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralized JDBC configuration.
 *
 * <p>Reads connection settings from {@code db.properties} on the classpath and
 * creates a new {@link Connection} for every call. A shared global connection is
 * intentionally not used because the TCP server handles clients concurrently.</p>
 */
public final class DatabaseConfig {

    private static final String CONFIG_FILE = "db.properties";

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        Properties properties = new Properties();

        try (InputStream input = DatabaseConfig.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Configuration file not found on classpath: " + CONFIG_FILE);
            }

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to read configuration file: " + CONFIG_FILE, e);
        }

        URL = require(properties, "db.url");
        USERNAME = require(properties, "db.username");
        PASSWORD = properties.getProperty("db.password", "");

        String driver = properties.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("JDBC driver not found: " + driver, e);
        }
    }

    private DatabaseConfig() {
    }

    /**
     * Opens a new database connection. The caller is responsible for closing it,
     * preferably with try-with-resources.
     *
     * @return a new JDBC connection
     * @throws SQLException if the connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    private static String require(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Missing required configuration property: " + key);
        }
        return value.trim();
    }
}
