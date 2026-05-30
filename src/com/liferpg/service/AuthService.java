package com.liferpg.service;

import com.liferpg.db.Database;
import com.liferpg.model.UserSession;
import com.liferpg.util.JsonUtil;
import com.liferpg.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AuthService {
    private AuthService() {}

    public static String signUp(String email, String password) {
        try (Connection conn = Database.getConnection()) {
            if (emailExists(conn, email)) {
                return "Email already registered";
            }
            String hash = PasswordUtil.hash(password);
            int userId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (email, password_hash) VALUES (?, ?)",
                    PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, email);
                ps.setString(2, hash);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                keys.next();
                userId = keys.getInt(1);
            }
            initNewUser(conn, userId);
            return "success";
        } catch (SQLException e) {
            return friendlyError(e);
        }
    }

    public static String login(String email, String password) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, password_hash FROM users WHERE email = ?")) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                return "User not found";
            }
            if (!PasswordUtil.verify(password, rs.getString("password_hash"))) {
                return "Invalid password";
            }
            int userId = rs.getInt("id");
            UserSession.set(userId, email);
            ensurePlayerRow(conn, userId);
            StatsService.ensureDefaultStats(userId);
            return "success";
        } catch (SQLException e) {
            return friendlyError(e);
        }
    }

    public static void logout() {
        UserSession.clear();
    }

    private static boolean emailExists(Connection conn, String email) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM users WHERE email = ?")) {
            ps.setString(1, email);
            return ps.executeQuery().next();
        }
    }

    private static void initNewUser(Connection conn, int userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO player_data (user_id) VALUES (?)")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO goals (user_id, main_goal, sub_goals_json) VALUES (?, '', '[]')")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
        StatsService.ensureDefaultStats(userId);
        HabitsService.seedDefaultsIfEmpty(userId);
    }

    private static void ensurePlayerRow(Connection conn, int userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT IGNORE INTO player_data (user_id) VALUES (?)")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT IGNORE INTO goals (user_id, main_goal, sub_goals_json) VALUES (?, '', '[]')")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    private static String friendlyError(SQLException e) {
        String msg = e.getMessage();
        if (msg != null && msg.contains("Communications link failure")) {
            return "Cannot connect to MySQL. Check config.properties and that MySQL is running.";
        }
        if (msg != null && msg.contains("Unknown database")) {
            return "Database life_rpg not found. Run sql/schema.sql first.";
        }
        return msg != null ? msg : "Database error";
    }
}
