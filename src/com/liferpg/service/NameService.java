package com.liferpg.service;

import com.liferpg.db.Database;
import com.liferpg.model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class NameService {
    private NameService() {}

    public static String getName() throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT player_name FROM player_data WHERE user_id = ?")) {
            ps.setInt(1, uid);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String n = rs.getString("player_name");
                return n != null && !n.isBlank() ? n : "Player";
            }
        }
        return "Player";
    }

    public static void setName(String name) throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE player_data SET player_name = ? WHERE user_id = ?")) {
            ps.setString(1, name.isBlank() ? "Player" : name);
            ps.setInt(2, uid);
            ps.executeUpdate();
        }
    }
}
