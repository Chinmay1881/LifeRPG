package com.liferpg;

import com.liferpg.db.SchemaBootstrap;
import com.liferpg.model.UserSession;
import com.liferpg.service.AuthService;
import com.liferpg.service.HabitsService;
import com.liferpg.service.PlayerService;
import com.liferpg.service.StatsService;

/** Quick smoke test — run: java -cp build;lib\... com.liferpg.VerifyDb */
public class VerifyDb {
    public static void main(String[] args) throws Exception {
        SchemaBootstrap.ensureSchema();
        System.out.println("Schema OK");

        String email = "demo@liferpg.test";
        String pass = "demo1234";
        AuthService.signUp(email, pass);
        String login = AuthService.login(email, pass);
        if (!"success".equals(login)) {
            throw new RuntimeException("Login failed: " + login);
        }
        System.out.println("Login OK user=" + UserSession.getUserId());

        int habits = HabitsService.load().size();
        int stats = StatsService.loadStats().size();
        int level = PlayerService.getLevel();
        System.out.println("Habits=" + habits + " Stats=" + stats + " Level=" + level);
        System.out.println("ALL CHECKS PASSED");
    }
}
