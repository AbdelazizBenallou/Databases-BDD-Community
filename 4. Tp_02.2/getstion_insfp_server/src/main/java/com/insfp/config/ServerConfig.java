package com.insfp.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ServerConfig {

    private static final String CONFIG_FILE = "server.properties";

    private static final String HOST;
    private static final int PORT;
    private static final int THREADS;

    static {
        Properties properties = new Properties();

        try (InputStream input = ServerConfig.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (input != null) {
                properties.load(input);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to read configuration file: " + CONFIG_FILE, e);
        }

        HOST = System.getProperty(
                "server.host",
                properties.getProperty("server.host", "0.0.0.0")).trim();

        PORT = parsePort(System.getProperty(
                "server.port",
                properties.getProperty("server.port", "5000")));

        THREADS = parseThreads(System.getProperty(
                "server.threads",
                properties.getProperty("server.threads", "50")));

        if (HOST.isEmpty()) {
            throw new IllegalStateException("server.host must not be empty");
        }
    }

    private ServerConfig() {
    }

    public static String getHost() {
        return HOST;
    }

    public static int getPort() {
        return PORT;
    }

    public static int getThreads() {
        return THREADS;
    }

    private static int parsePort(String value) {
        try {
            int port = Integer.parseInt(value.trim());
            if (port < 1 || port > 65535) {
                throw new NumberFormatException("out of range");
            }
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid server.port: " + value, e);
        }
    }

    private static int parseThreads(String value) {
        try {
            int threads = Integer.parseInt(value.trim());
            if (threads < 1) {
                throw new NumberFormatException("out of range");
            }
            return threads;
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid server.threads: " + value, e);
        }
    }
}
