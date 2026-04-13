package com.pethealthtracker.app.api;

/**
 * Holds the logged-in user after a successful {@code /auth/login} call.
 */
public final class AppSession {

    private static Long userId;
    private static String username;

    private AppSession() {
    }

    public static void setUser(Long id, String name) {
        userId = id;
        username = name;
    }

    public static void clear() {
        userId = null;
        username = null;
    }

    public static Long getUserId() {
        return userId;
    }

    public static String getUsername() {
        return username;
    }

    public static boolean isLoggedIn() {
        return username != null && !username.isBlank();
    }
}
