package com.liferpg.service;

import com.liferpg.db.Database;
import com.liferpg.model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class StatsService {
    public static final List<String> BASE_STATS = Arrays.asList(
            "Strength", "Fitness", "Vitality", "Intelligence", "Discipline",
            "Calm", "Charisma", "Money Skills", "Consistency", "Self-Respect", "Creativity");

    private StatsService() {}

    public static void ensureDefaultStats(int userId) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            for (String stat : BASE_STATS) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT IGNORE INTO user_stats (user_id, stat_name, value) VALUES (?,?,1.0)")) {
                    ps.setInt(1, userId);
                    ps.setString(2, stat);
                    ps.executeUpdate();
                }
            }
        }
    }

    public static Map<String, Double> loadStats() throws SQLException {
        int uid = UserSession.getUserId();
        Map<String, Double> stats = new LinkedHashMap<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT stat_name, value FROM user_stats WHERE user_id = ?")) {
            ps.setInt(1, uid);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                stats.put(rs.getString("stat_name"), rs.getDouble("value"));
            }
        }
        for (String s : BASE_STATS) {
            stats.putIfAbsent(s, 1.0);
        }
        List<String> kids = loadCreativityChildren();
        if (!kids.isEmpty()) {
            double sum = 0;
            for (String k : kids) {
                sum += stats.getOrDefault(k, 1.0);
            }
            stats.put("Creativity", sum / kids.size());
        }
        return stats;
    }

    public static void saveStat(String name, double value) throws SQLException {
        int uid = UserSession.getUserId();
        value = Math.max(1, Math.min(100, value));
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO user_stats (user_id, stat_name, value) VALUES (?,?,?) "
                             + "ON DUPLICATE KEY UPDATE value = ?")) {
            ps.setInt(1, uid);
            ps.setString(2, name);
            ps.setDouble(3, value);
            ps.setDouble(4, value);
            ps.executeUpdate();
        }
    }

    public static List<String> loadCreativityChildren() throws SQLException {
        int uid = UserSession.getUserId();
        List<String> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT name FROM creativity_children WHERE user_id = ? ORDER BY id")) {
            ps.setInt(1, uid);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString("name"));
            }
        }
        return list;
    }

    public static void addCreativityChild(String name) throws SQLException {
        if (name == null || name.isBlank()) return;
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO creativity_children (user_id, name) VALUES (?,?)")) {
            ps.setInt(1, uid);
            ps.setString(2, name.trim());
            ps.executeUpdate();
        }
        ensureDefaultStats(uid);
        saveStat(name.trim(), 1.0);
    }

    public static void apply(Map<String, Integer> effects, boolean positive) throws SQLException {
        Map<String, Double> stats = loadStats();
        for (Map.Entry<String, Integer> e : effects.entrySet()) {
            int v = e.getValue();
            if (v == 0) continue;
            double delta = v * (positive ? 1 : -1);
            double newVal = stats.getOrDefault(e.getKey(), 1.0) + delta;
            newVal = Math.max(1, Math.min(100, newVal));
            stats.put(e.getKey(), newVal);
            saveStat(e.getKey(), newVal);
        }
        if (positive) {
            saveStat("Consistency", Math.max(1, Math.min(100, stats.getOrDefault("Consistency", 1.0) + 1)));
            saveStat("Self-Respect", Math.max(1, Math.min(100, stats.getOrDefault("Self-Respect", 1.0) + 1)));
        } else {
            saveStat("Self-Respect", Math.max(1, Math.min(100, stats.getOrDefault("Self-Respect", 1.0) - 2)));
        }
        recalcCreativity();
        DailyStatsService.ensureTodaySnapshot(loadStatsAsIntMap());
    }

    public static void decay() throws SQLException {
        int uid = UserSession.getUserId();
        LocalDateTime last = null;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT last_decay FROM player_data WHERE user_id = ?")) {
            ps.setInt(1, uid);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Timestamp ts = rs.getTimestamp("last_decay");
                if (ts != null) last = ts.toLocalDateTime();
            }
        }
        if (last == null) {
            last = LocalDateTime.now().minusDays(4);
        }
        if (java.time.Duration.between(last, LocalDateTime.now()).toDays() > 3) {
            Map<String, Double> all = loadStats();
            for (Map.Entry<String, Double> e : all.entrySet()) {
                saveStat(e.getKey(), Math.max(1, e.getValue() * 0.98));
            }
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE player_data SET last_decay = ? WHERE user_id = ?")) {
                ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
                ps.setInt(2, uid);
                ps.executeUpdate();
            }
        }
    }

    private static void recalcCreativity() throws SQLException {
        List<String> kids = loadCreativityChildren();
        if (kids.isEmpty()) return;
        Map<String, Double> stats = loadStats();
        double sum = 0;
        for (String k : kids) {
            sum += stats.getOrDefault(k, 1.0);
        }
        saveStat("Creativity", sum / kids.size());
    }

    public static Map<String, Integer> loadStatsAsIntMap() throws SQLException {
        Map<String, Double> d = loadStats();
        Map<String, Integer> out = new LinkedHashMap<>();
        out.put("strength", (int) Math.round(d.getOrDefault("Strength", 1.0)));
        out.put("health", (int) Math.round(d.getOrDefault("Vitality", d.getOrDefault("Fitness", 1.0))));
        out.put("discipline", (int) Math.round(d.getOrDefault("Discipline", 1.0)));
        out.put("focus", (int) Math.round(d.getOrDefault("Intelligence", 1.0)));
        out.put("skills", (int) Math.round(d.getOrDefault("Money Skills", 1.0)));
        out.put("charisma", (int) Math.round(d.getOrDefault("Charisma", 1.0)));
        out.put("calm", (int) Math.round(d.getOrDefault("Calm", 1.0)));
        return out;
    }
}
