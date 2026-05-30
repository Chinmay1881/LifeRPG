package com.liferpg.service;

import com.liferpg.db.Database;
import com.liferpg.model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class JournalService {
    private JournalService() {}

    public static String todayKey() {
        return LogService.todayKey();
    }

    public static String loadForDate(String dateKey) throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT content FROM journal_entries WHERE user_id = ? AND date_key = ?")) {
            ps.setInt(1, uid);
            ps.setString(2, dateKey);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("content");
            }
        }
        return "";
    }

    public static void save(String content) throws SQLException {
        String dateKey = todayKey();
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO journal_entries (user_id, date_key, content) VALUES (?,?,?) "
                             + "ON DUPLICATE KEY UPDATE content = ?")) {
            ps.setInt(1, uid);
            ps.setString(2, dateKey);
            ps.setString(3, content);
            ps.setString(4, content);
            ps.executeUpdate();
        }
        // sync into daily log for calendar view
        syncJournalToDailyLog(dateKey, content);
    }

    private static void syncJournalToDailyLog(String dateKey, String content) throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO daily_logs (user_id, date_key, done_json, bad_json, journal) "
                             + "VALUES (?,?,'[]','[]',?) ON DUPLICATE KEY UPDATE journal = ?")) {
            ps.setInt(1, uid);
            ps.setString(2, dateKey);
            ps.setString(3, content);
            ps.setString(4, content);
            ps.executeUpdate();
        }
    }
}
