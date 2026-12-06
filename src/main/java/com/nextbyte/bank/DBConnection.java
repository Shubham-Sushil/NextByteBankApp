
package com.nextbyte.bank;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.InputStream;
import java.util.Properties;

public class DBConnection {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = DBConnection.class
                .getClassLoader()
                .getResourceAsStream("database.properties")) {

            if (input == null) {
                throw new RuntimeException(
                    "database.properties file not found!"
                );
            }

            properties.load(input);

        } catch (Exception e) {
            throw new RuntimeException(
                "Unable to load database configuration", e
            );
        }
    }

    public static Connection getConnection() {

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            return DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.username"),
                properties.getProperty("db.password")
            );

        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException(
                "Database connection failed!", e
            );
        }
    }
}
