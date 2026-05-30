package com.liferpg.service;

import com.liferpg.db.Database;
import com.liferpg.model.Habit;
import com.liferpg.model.UserSession;
import com.liferpg.util.JsonUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HabitsService {
    private HabitsService() {}

    public static List<Habit> load() throws SQLException {
        int uid = UserSession.getUserId();
        List<Habit> habits = loadForUser(uid);
        if (habits.isEmpty()) {
            seedDefaultsIfEmpty(uid);
            habits = loadForUser(uid);
        }
        habits.sort((a, b) -> {
            if (a.positive && !b.positive) return -1;
            if (!a.positive && b.positive) return 1;
            return a.name.compareToIgnoreCase(b.name);
        });
        return habits;
    }

    public static void save(List<Habit> habits) throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection()) {
            try (PreparedStatement del = conn.prepareStatement("DELETE FROM habits WHERE user_id = ?")) {
                del.setInt(1, uid);
                del.executeUpdate();
            }
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO habits (user_id, name, is_positive, effects_json, sort_order) VALUES (?,?,?,?,?)")) {
                for (int i = 0; i < habits.size(); i++) {
                    Habit h = habits.get(i);
                    ins.setInt(1, uid);
                    ins.setString(2, h.name);
                    ins.setBoolean(3, h.positive);
                    ins.setString(4, JsonUtil.mapToJson(h.effects));
                    ins.setInt(5, i);
                    ins.addBatch();
                }
                ins.executeBatch();
            }
        }
    }

    public static void seedDefaultsIfEmpty(int userId) throws SQLException {
        if (!loadForUser(userId).isEmpty()) return;

        List<Habit> defaults = new ArrayList<>();
        defaults.add(new Habit("Gym Workout", true, mapOf(
                "Strength", 3, "Fitness", 3, "Self-Respect", 2)));
        defaults.add(new Habit("Meditate 20 mins", true, mapOf(
                "Calm", 3, "Discipline", 2)));
        defaults.add(new Habit("10,000 Steps", true, mapOf("Fitness", 3)));
        defaults.add(new Habit("Study / Skill Learning", true, mapOf(
                "Intelligence", 3, "Money Skills", 2)));
        defaults.add(new Habit("Communication Practice", true, mapOf("Charisma", 3)));
        defaults.add(new Habit("junk eating", false, mapOf(
                "Vitality", 3, "Self-Respect", 2)));
        defaults.add(new Habit("Doomscrolling", false, mapOf(
                "Discipline", 2, "Charisma", 1)));

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO habits (user_id, name, is_positive, effects_json, sort_order) VALUES (?,?,?,?,?)")) {
            for (int i = 0; i < defaults.size(); i++) {
                Habit h = defaults.get(i);
                ps.setInt(1, userId);
                ps.setString(2, h.name);
                ps.setBoolean(3, h.positive);
                ps.setString(4, JsonUtil.mapToJson(h.effects));
                ps.setInt(5, i);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static List<Habit> loadForUser(int userId) throws SQLException {
        List<Habit> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, name, is_positive, effects_json FROM habits WHERE user_id = ? ORDER BY sort_order")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Habit h = new Habit();
                h.id = rs.getInt("id");
                h.name = rs.getString("name");
                h.positive = rs.getBoolean("is_positive");
                h.effects = JsonUtil.jsonToIntMap(rs.getString("effects_json"));
                list.add(h);
            }
        }
        return list;
    }

    private static Map<String, Integer> mapOf(Object... kv) {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], (Integer) kv[i + 1]);
        }
        return m;
    }
}
