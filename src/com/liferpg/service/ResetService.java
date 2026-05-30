package com.liferpg.service;

import com.liferpg.db.Database;
import com.liferpg.model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public final class ResetService {
    private ResetService() {}

    public static void resetEverything() throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                deleteWhere(conn, "DELETE FROM daily_stats_snapshots WHERE user_id = ?", uid);
                deleteWhere(conn, "DELETE FROM journal_entries WHERE user_id = ?", uid);
                deleteWhere(conn, "DELETE FROM daily_logs WHERE user_id = ?", uid);
                deleteWhere(conn, "DELETE FROM creativity_children WHERE user_id = ?", uid);
                deleteWhere(conn, "DELETE FROM habits WHERE user_id = ?", uid);
                deleteWhere(conn, "DELETE FROM user_stats WHERE user_id = ?", uid);

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE player_data SET player_name='Player', xp=0, level=0, last_decay=NULL, "
                                + "last_stats_snapshot_date=NULL WHERE user_id = ?")) {
                    ps.setInt(1, uid);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE goals SET main_goal='', sub_goals_json='[]' WHERE user_id = ?")) {
                    ps.setInt(1, uid);
                    ps.executeUpdate();
                }

                StatsService.ensureDefaultStats(uid);
                HabitsService.seedDefaultsIfEmpty(uid);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private static void deleteWhere(Connection conn, String sql, int uid) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uid);
            ps.executeUpdate();
        }
    }
}
