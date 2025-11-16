package org.example;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static final String CONFIG_FILE = "config.properties";
    private final Properties properties = new Properties();
    private HikariDataSource dataSource;

    public DBConnection() {
        loadConfig();
        setupPool();
    }

    private void loadConfig() {
        try (InputStream in = DBConnection.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (in == null) {
                System.out.println("config.properties not found!");
                return;
            }

            properties.load(in);

        } catch (IOException e) {
            System.out.println("Error reading config.properties: " + e.getMessage());
        }
    }

    private void setupPool() {
        String url  = properties.getProperty("URL");
        String user = properties.getProperty("USER");
        String pass = properties.getProperty("PASS");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(pass);

        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);

        dataSource = new HikariDataSource(config);
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }


}
