package com.exampro.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

public final class DatabaseConfig {

    private static final String PROPERTIES_FILE = "/db.properties";
    private static String url;
    private static String username;
    private static String password;
    private static String driver;

    static {
        loadConfiguration();
    }

    private DatabaseConfig() {
    }

    private static void loadConfiguration() {
        Properties props = new Properties();
        try (InputStream is = DatabaseConfig.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load database configuration from " + PROPERTIES_FILE, e);
        }

        url = System.getProperty("exampro.db.url",
                System.getenv().getOrDefault("EXAMPRO_DB_URL", props.getProperty("db.url")));
        username = System.getProperty("exampro.db.username",
                System.getenv().getOrDefault("EXAMPRO_DB_USERNAME", props.getProperty("db.username")));
        password = System.getProperty("exampro.db.password",
                System.getenv().getOrDefault("EXAMPRO_DB_PASSWORD", props.getProperty("db.password")));
        driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC Driver not found: " + driver, e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public static void overrideConnection(String customUrl, String customUser, String customPassword) {
        url = customUrl;
        username = customUser;
        password = customPassword;
    }

    public static void initializeDatabase() throws SQLException {
        try (InputStream is = DatabaseConfig.class.getResourceAsStream("/sql/schema.sql")) {
            if (is == null) {
                throw new IllegalStateException("Schema file /sql/schema.sql not found on classpath.");
            }
            String sqlScript;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                sqlScript = reader.lines()
                        .filter(line -> !line.trim().startsWith("--"))
                        .collect(Collectors.joining("\n"));
            }

            String[] statements = sqlScript.split(";");
            try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
                for (String rawStatement : statements) {
                    String trimmed = rawStatement.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    // Skip CREATE DATABASE / USE when connecting directly to a specific test/target DB
                    String upper = trimmed.toUpperCase();
                    if (upper.startsWith("CREATE DATABASE") || upper.startsWith("USE ")) {
                        continue;
                    }
                    stmt.execute(trimmed);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read schema.sql", e);
        }
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
