package com.liferpg.service;

import com.liferpg.db.Database;
import com.liferpg.model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class PlayerService {
    private PlayerService() {}

    public static int getXP() throws SQLException {
        return getIntColumn("xp", 0);
    }

    public static int getLevel() throws SQLException {
        return getIntColumn("level", 0);
    }

    public static boolean addXP(int amount) throws SQLException {
        int uid = UserSession.getUserId();
        int xp = getXP();
        int level = getLevel();
        xp += amount;
        boolean leveledUp = false;
        while (xp >= level * 100) {
            level++;
            leveledUp = true;
        }
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE player_data SET xp = ?, level = ? WHERE user_id = ?")) {
            ps.setInt(1, xp);
            ps.setInt(2, level);
            ps.setInt(3, uid);
            ps.executeUpdate();
        }
        return leveledUp;
    }

    public static double getXpProgress() throws SQLException {
        int xp = getXP();
        int level = getLevel();
        if (level == 0) return xp / 100.0;
        int prev = (level - 1) * 100;
        int next = level * 100;
        return (xp - prev) / (double) (next - prev);
    }

    public static int getXpCap() throws SQLException {
        int level = getLevel();
        return level == 0 ? 100 : level * 100;
    }

    private static int getIntColumn(String col, int def) throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT " + col + " FROM player_data WHERE user_id = ?")) {
            ps.setInt(1, uid);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(col);
        }
        return def;
    }
}
