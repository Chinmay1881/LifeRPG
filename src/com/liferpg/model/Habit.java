package com.liferpg.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Habit {
    public int id;
    public String name;
    public boolean positive;
    public Map<String, Integer> effects = new LinkedHashMap<>();

    public Habit() {}

    public Habit(String name, boolean positive, Map<String, Integer> effects) {
        this.name = name;
        this.positive = positive;
        this.effects = effects != null ? effects : new LinkedHashMap<>();
    }
}
