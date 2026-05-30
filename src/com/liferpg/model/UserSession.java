package com.liferpg.model;

public final class UserSession {
    private static int userId = -1;
    private static String email = "";

    private UserSession() {}

    public static void set(int id, String userEmail) {
        userId = id;
        email = userEmail;
    }

    public static int getUserId() {
        return userId;
    }

    public static String getEmail() {
        return email;
    }

    public static boolean isLoggedIn() {
        return userId > 0;
    }

    public static void clear() {
        userId = -1;
        email = "";
    }
}
