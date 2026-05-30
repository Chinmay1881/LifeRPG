package com.liferpg.util;

import java.awt.Color;

public final class TitleUtil {
    private TitleUtil() {}

    public static String getTitle(int level) {
        if (level == 0) return "Rookie Adventurer";
        if (level <= 3) return "Beginner";
        if (level <= 6) return "Explorer";
        if (level <= 9) return "Disciplined";
        if (level <= 14) return "Warrior";
        if (level <= 19) return "Master in Training";
        if (level <= 24) return "Master of Habits";
        if (level <= 29) return "Elite Champion";
        if (level <= 34) return "Grandmaster";
        if (level <= 39) return "Shadow Grandmaster";
        if (level <= 44) return "Mythic Legend";
        if (level <= 49) return "Ascended Mythic";
        if (level <= 54) return "Eternal Guardian";
        if (level <= 59) return "Celestial Hero";
        if (level <= 64) return "Divine Overlord";
        if (level <= 69) return "Cosmic Titan";
        if (level <= 74) return "Transcendent Force";
        if (level <= 79) return "Infinity Wielder";
        return "God-Tier Being";
    }

    public static Color getTitleColor(int level) {
        if (level <= 6) return new Color(0x69F0AE);
        if (level <= 14) return new Color(0x40C4FF);
        if (level <= 24) return new Color(0x448AFF);
        if (level <= 34) return new Color(0xE040FB);
        if (level <= 49) return new Color(0x7C4DFF);
        if (level <= 64) return new Color(0xFFD740);
        if (level <= 79) return new Color(0xFFAB40);
        return AppTheme.DANGER;
    }
}
