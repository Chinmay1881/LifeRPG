package com.liferpg.db;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private static final Properties PROPS = new Properties();

    static {
        load();
    }

    private Config() {}

    private static void load() {
        Path local = Path.of("config.properties");
        try (InputStream in = Files.exists(local)
                ? new FileInputStream(local.toFile())
                : Config.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (Exception ignored) {
            // defaults below
        }
    }

    public static String getUrl() {
        return PROPS.getProperty("db.url",
                "jdbc:mysql://localhost:3306/life_rpg?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    public static String getUser() {
        return PROPS.getProperty("db.user", "root");
    }

    public static String getPassword() {
        return PROPS.getProperty("db.password", "");
    }
}
