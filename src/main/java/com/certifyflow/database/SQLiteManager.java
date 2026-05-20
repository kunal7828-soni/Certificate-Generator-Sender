package com.certifyflow.database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the SQLite database connection and initialization.
 */
public class SQLiteManager {

    private static final String DB_URL = "jdbc:sqlite:certifyflow.db";
    private static Connection connection;

    /**
     * Initializes the database connection and creates tables if they don't exist.
     */
    public static void initialize() {
        try {
            // Load class to ensure JDBC driver is registered
            Class.forName("org.sqlite.JDBC");
            
            connection = DriverManager.getConnection(DB_URL);
            createTables();
            System.out.println("Database initialized successfully.");
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void createTables() throws SQLException {
        if (connection == null) return;

        try (Statement stmt = connection.createStatement()) {
            // Settings Table
            String sqlSettings = "CREATE TABLE IF NOT EXISTS settings (" +
                    "key TEXT PRIMARY KEY," +
                    "value TEXT" +
                    ");";
            stmt.execute(sqlSettings);

            // Templates Table
            String sqlTemplates = "CREATE TABLE IF NOT EXISTS templates (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "file_path TEXT NOT NULL," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ");";
            stmt.execute(sqlTemplates);

            // Generation History
            String sqlHistory = "CREATE TABLE IF NOT EXISTS history (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "batch_name TEXT," +
                    "success_count INTEGER," +
                    "fail_count INTEGER," +
                    "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ");";
            stmt.execute(sqlHistory);
        }
    }

    /**
     * Gets the active database connection.
     */
    public static Connection getConnection() {
        if (connection == null) {
            initialize();
        }
        return connection;
    }

    /**
     * Closes the database connection.
     */
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database: " + e.getMessage());
        }
    }
}
