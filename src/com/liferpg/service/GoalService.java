package com.liferpg.service;

import com.liferpg.db.Database;
import com.liferpg.model.UserSession;
import com.liferpg.util.JsonUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class GoalService {
    private GoalService() {}

    public static String getMainGoal() throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT main_goal FROM goals WHERE user_id = ?")) {
            ps.setInt(1, UserSession.getUserId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String g = rs.getString("main_goal");
                return g != null ? g : "";
            }
        }
        return "";
    }

    public static void setMainGoal(String goal) throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE goals SET main_goal = ? WHERE user_id = ?")) {
            ps.setString(1, goal);
            ps.setInt(2, uid);
            ps.executeUpdate();
        }
    }

    public static List<String> getSubGoals() throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT sub_goals_json FROM goals WHERE user_id = ?")) {
            ps.setInt(1, UserSession.getUserId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return JsonUtil.jsonToStringList(rs.getString("sub_goals_json"));
            }
        }
        return new ArrayList<>();
    }

    public static void saveSubGoals(List<String> goals) throws SQLException {
        int uid = UserSession.getUserId();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE goals SET sub_goals_json = ? WHERE user_id = ?")) {
            ps.setString(1, JsonUtil.listToJson(goals));
            ps.setInt(2, uid);
            ps.executeUpdate();
        }
    }
}
