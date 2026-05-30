package com.liferpg.service;

import com.liferpg.db.Database;
import com.liferpg.model.DailyStats;
import com.liferpg.model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class DailyStatsService {
    private DailyStatsService() {}

    public static String todayKey() {
        return LogService.todayKey();
    }

    public static void ensureTodaySnapshot(Map<String, Integer> currentStats) throws SQLException {
        int uid = UserSession.getUserId();
        String today = todayKey();
        String lastSaved = null;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT last_stats_snapshot_date FROM player_data WHERE user_id = ?")) {
            ps.setInt(1, uid);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                lastSaved = rs.getString("last_stats_snapshot_date");
            }
        }

        if (lastSaved == null) {
            saveSnapshot(today, currentStats);
            updateLastSaved(today);
            return;
        }
        if (!lastSaved.equals(today)) {
            saveSnapshot(lastSaved, currentStats);
            updateLastSaved(today);
        }
    }

    private static void updateLastSaved(String date) throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE player_data SET last_stats_snapshot_date = ? WHERE user_id = ?")) {
            ps.setString(1, date);
            ps.setInt(2, uid);
            ps.executeUpdate();
        }
    }

    private static void saveSnapshot(String date, Map<String, Integer> stats) throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO daily_stats_snapshots "
                             + "(user_id, date_key, strength, health, discipline, focus, skills, charisma, calm) "
                             + "VALUES (?,?,?,?,?,?,?,?,?) "
                             + "ON DUPLICATE KEY UPDATE strength=?, health=?, discipline=?, focus=?, "
                             + "skills=?, charisma=?, calm=?")) {
            int s = stats.getOrDefault("strength", 0);
            int h = stats.getOrDefault("health", 0);
            int d = stats.getOrDefault("discipline", 0);
            int f = stats.getOrDefault("focus", 0);
            int sk = stats.getOrDefault("skills", 0);
            int c = stats.getOrDefault("charisma", 0);
            int ca = stats.getOrDefault("calm", 0);
            ps.setInt(1, uid);
            ps.setString(2, date);
            ps.setInt(3, s);
            ps.setInt(4, h);
            ps.setInt(5, d);
            ps.setInt(6, f);
            ps.setInt(7, sk);
            ps.setInt(8, c);
            ps.setInt(9, ca);
            ps.setInt(10, s);
            ps.setInt(11, h);
            ps.setInt(12, d);
            ps.setInt(13, f);
            ps.setInt(14, sk);
            ps.setInt(15, c);
            ps.setInt(16, ca);
            ps.executeUpdate();
        }
    }

    public static List<DailyStats> getAllSnapshots() throws SQLException {
        int uid = UserSession.getUserId();
        List<DailyStats> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT date_key, strength, health, discipline, focus, skills, charisma, calm "
                             + "FROM daily_stats_snapshots WHERE user_id = ? ORDER BY date_key")) {
            ps.setInt(1, uid);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new DailyStats(
                        rs.getString("date_key"),
                        rs.getInt("strength"),
                        rs.getInt("health"),
                        rs.getInt("discipline"),
                        rs.getInt("focus"),
                        rs.getInt("skills"),
                        rs.getInt("charisma"),
                        rs.getInt("calm")));
            }
        }
        return list;
    }
}
