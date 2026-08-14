package com.bank;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String URL = "jdbc:h2:./bankdb;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, "sa", "");
    }

    public static void initializeDatabase() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            InputStream inputStream = DBConnection.class.getClassLoader().getResourceAsStream("schema.sql");
            if (inputStream == null) {
                throw new IllegalStateException("schema.sql not found in resources");
            }

            statement.execute("DROP TABLE IF EXISTS transactions");
            statement.execute("DROP TABLE IF EXISTS accounts");

            String schemaSql = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            for (String sql : schemaSql.split(";")) {
                String trimmed = sql.trim();
                if (!trimmed.isEmpty()) {
                    statement.execute(trimmed);
                }
            }
        } catch (IOException e) {
            throw new SQLException("Failed to load schema.sql", e);
        }
    }
}
