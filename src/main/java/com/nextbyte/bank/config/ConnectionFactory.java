package com.nextbyte.bank.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class ConnectionFactory {

    private static volatile HikariDataSource dataSource;

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    private static HikariDataSource getDataSource() {
        HikariDataSource current = dataSource;
        if (current == null) {
            synchronized (ConnectionFactory.class) {
                current = dataSource;
                if (current == null) {
                    current = buildDataSource();
                    dataSource = current;
                }
            }
        }
        return current;
    }

    private static HikariDataSource buildDataSource() {
        Properties props = loadProperties();

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(props.getProperty("db.url"));
        config.setDriverClassName(props.getProperty("db.driver", "com.microsoft.sqlserver.jdbc.SQLServerDriver"));
        config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maxSize", "10")));
        config.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minIdle", "2")));
        config.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeoutMs", "30000")));
        config.setPoolName("NextByteBankPool");

        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");
        if (username != null && !username.isBlank()) {
            config.setUsername(username);
            config.setPassword(password);
        }

        return new HikariDataSource(config);
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        InputStream in = null;
        try {
            in = ConnectionFactory.class.getClassLoader().getResourceAsStream("db.properties");
            if (in == null) {
                throw new IllegalStateException("Missing db.properties on classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load db.properties", e);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
        return props;
    }

    public static void shutdown() {
        HikariDataSource current = dataSource;
        if (current != null && !current.isClosed()) {
            current.close();
        }
    }
}