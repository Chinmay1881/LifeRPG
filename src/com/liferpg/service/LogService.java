package com.liferpg.service;

import com.liferpg.db.Database;
import com.liferpg.model.UserSession;
import com.liferpg.util.JsonUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class LogService {
    private LogService() {}

    public static String todayKey() {
        LocalDate d = LocalDate.now();
        return d.getYear() + "-" + d.getMonthValue() + "-" + d.getDayOfMonth();
    }

    public static Map<String, Object> getLog(String dateKey) throws SQLException {
        int uid = UserSession.getUserId();
        Map<String, Object> log = new HashMap<>();
        log.put("done", new ArrayList<String>());
        log.put("bad", new ArrayList<String>());
        log.put("journal", "");

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT done_json, bad_json, journal FROM daily_logs WHERE user_id = ? AND date_key = ?")) {
            ps.setInt(1, uid);
            ps.setString(2, dateKey);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                log.put("done", JsonUtil.jsonToStringList(rs.getString("done_json")));
                log.put("bad", JsonUtil.jsonToStringList(rs.getString("bad_json")));
                String j = rs.getString("journal");
                log.put("journal", j != null ? j : "");
            }
        }

        String journalEntry = JournalService.loadForDate(dateKey);
        if (journalEntry != null && !journalEntry.isEmpty()) {
            log.put("journal", journalEntry);
        }
        return log;
    }

    @SuppressWarnings("unchecked")
    public static void appendHabit(String habit, boolean positive) throws SQLException {
        Map<String, Object> log = getLog(todayKey());
        List<String> list = positive
                ? (List<String>) log.get("done")
                : (List<String>) log.get("bad");
        list.add(habit);
        saveLog(todayKey(), log);
    }

    @SuppressWarnings("unchecked")
    public static void removeHabit(String name, boolean positive) throws SQLException {
        Map<String, Object> log = getLog(todayKey());
        List<String> list = positive
                ? (List<String>) log.get("done")
                : (List<String>) log.get("bad");
        list.remove(name);
        saveLog(todayKey(), log);
    }

    @SuppressWarnings("unchecked")
    private static void saveLog(String dateKey, Map<String, Object> log) throws SQLException {
        int uid = UserSession.getUserId();
        List<String> done = (List<String>) log.get("done");
        List<String> bad = (List<String>) log.get("bad");
        String journal = (String) log.getOrDefault("journal", "");

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO daily_logs (user_id, date_key, done_json, bad_json, journal) "
                             + "VALUES (?,?,?,?,?) ON DUPLICATE KEY UPDATE done_json=?, bad_json=?, journal=?")) {
            ps.setInt(1, uid);
            ps.setString(2, dateKey);
            ps.setString(3, JsonUtil.listToJson(done));
            ps.setString(4, JsonUtil.listToJson(bad));
            ps.setString(5, journal);
            ps.setString(6, JsonUtil.listToJson(done));
            ps.setString(7, JsonUtil.listToJson(bad));
            ps.setString(8, journal);
            ps.executeUpdate();
        }
    }
}
