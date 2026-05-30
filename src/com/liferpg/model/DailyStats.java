package com.liferpg.model;

public class DailyStats {
    public String date;
    public int strength;
    public int health;
    public int discipline;
    public int focus;
    public int skills;
    public int charisma;
    public int calm;

    public DailyStats(String date, int strength, int health, int discipline, int focus,
                      int skills, int charisma, int calm) {
        this.date = date;
        this.strength = strength;
        this.health = health;
        this.discipline = discipline;
        this.focus = focus;
        this.skills = skills;
        this.charisma = charisma;
        this.calm = calm;
    }
}
