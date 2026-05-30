
package com.liferpg.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/** Creates database and tables on first run if missing. */
public final class SchemaBootstrap {
    private SchemaBootstrap() {}

    public static void ensureSchema() {
        try {
            createDatabaseIfNeeded();
            runSchemaStatements();
        } catch (SQLException e) {
            throw new RuntimeException("Database setup failed: " + e.getMessage(), e);
        }
    }

    private static void createDatabaseIfNeeded() throws SQLException {
        String baseUrl = Config.getUrl().replaceAll("/life_rpg\\?.*", "/");
        if (!baseUrl.endsWith("/")) {
            int idx = Config.getUrl().indexOf("/", "jdbc:mysql://".length());
            baseUrl = Config.getUrl().substring(0, idx + 1);
        }
        try (Connection conn = DriverManager.getConnection(
                baseUrl + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                Config.getUser(), Config.getPassword());
             Statement st = conn.createStatement()) {
            st.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS life_rpg CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
    }

    private static void runSchemaStatements() throws SQLException {
        String sql = loadSchemaSql();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement()) {
            for (String stmt : sql.split(";")) {
                String s = stmt.trim();
                if (s.isEmpty() || s.startsWith("--")) continue;
                if (s.equalsIgnoreCase("USE life_rpg")) continue;
                if (s.toUpperCase().startsWith("CREATE DATABASE")) continue;
                st.execute(s);
            }
        }
    }

    private static String loadSchemaSql() throws SQLException {
        Path[] paths = {
                Path.of("sql", "schema.sql"),
                Path.of("..", "sql", "schema.sql"),
                Path.of(System.getProperty("user.dir"), "sql", "schema.sql")
        };
        for (Path p : paths) {
            if (Files.exists(p)) {
                try {
                    return Files.readAllLines(p).stream()
                            .filter(line -> !line.trim().startsWith("--"))
                            .collect(Collectors.joining("\n"));
                } catch (IOException e) {
                    throw new SQLException("Cannot read schema: " + p, e);
                }
            }
        }
        return embeddedSchema();
    }

    private static String embeddedSchema() {
        return String.join(";",
                "CREATE TABLE IF NOT EXISTS users (id INT AUTO_INCREMENT PRIMARY KEY, email VARCHAR(255) NOT NULL UNIQUE, password_hash VARCHAR(255) NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
                "CREATE TABLE IF NOT EXISTS player_data (user_id INT PRIMARY KEY, player_name VARCHAR(100) NOT NULL DEFAULT 'Player', xp INT NOT NULL DEFAULT 0, level INT NOT NULL DEFAULT 0, last_decay DATETIME NULL, last_stats_snapshot_date VARCHAR(20) NULL, FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS user_stats (user_id INT NOT NULL, stat_name VARCHAR(100) NOT NULL, value DOUBLE NOT NULL DEFAULT 1.0, PRIMARY KEY (user_id, stat_name), FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS habits (id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, name VARCHAR(255) NOT NULL, is_positive TINYINT(1) NOT NULL DEFAULT 1, effects_json TEXT NOT NULL, sort_order INT NOT NULL DEFAULT 0, FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS goals (user_id INT PRIMARY KEY, main_goal TEXT, sub_goals_json TEXT, FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS creativity_children (id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, name VARCHAR(100) NOT NULL, FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS daily_logs (user_id INT NOT NULL, date_key VARCHAR(20) NOT NULL, done_json TEXT, bad_json TEXT, journal TEXT, PRIMARY KEY (user_id, date_key), FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS journal_entries (user_id INT NOT NULL, date_key VARCHAR(20) NOT NULL, content TEXT, PRIMARY KEY (user_id, date_key), FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS daily_stats_snapshots (id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, date_key VARCHAR(20) NOT NULL, strength INT NOT NULL DEFAULT 0, health INT NOT NULL DEFAULT 0, discipline INT NOT NULL DEFAULT 0, focus INT NOT NULL DEFAULT 0, skills INT NOT NULL DEFAULT 0, charisma INT NOT NULL DEFAULT 0, calm INT NOT NULL DEFAULT 0, UNIQUE KEY uk_user_date (user_id, date_key), FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)"
        );
    }
}
