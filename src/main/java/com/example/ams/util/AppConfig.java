package com.example.ams.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class AppConfig {

    private static final Properties P = new Properties();
    private static final Properties OVERRIDES = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) {
                throw new IllegalStateException("Cannot find application.properties");
            }

            P.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private AppConfig() {}

    // Ưu tiên biến môi trường; nếu không có thì dùng application.properties.
    private static String getConfigValue(String environmentKey, String propertyKey) {
        String value = System.getenv(environmentKey);

        if (value != null && !value.isBlank()) {
            return value;
        }

        return P.getProperty(propertyKey);
    }

    // Đọc cấu hình ứng dụng.
    public static String get(String key) {
        String override = OVERRIDES.getProperty(key);
        if (override != null) return override;
        switch (key) {
            case "google.client.id":
                return getConfigValue("GOOGLE_CLIENT_ID", key);
            case "google.client.secret":
                return getConfigValue("GOOGLE_CLIENT_SECRET", key);
            case "google.redirect.uri":
                return getConfigValue("GOOGLE_REDIRECT_URI", key);
            case "db.url":
                return getConfigValue("SUPABASE_DB_URL", "db.url");
            case "db.username":
                return getConfigValue("SUPABASE_DB_USERNAME", "db.username");
            case "db.password":
                return getConfigValue("SUPABASE_DB_PASSWORD", "db.password");
            default:
                return P.getProperty(key);
        }
    }

    // Đọc số nguyên hoặc dùng giá trị mặc định.
    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : Boolean.parseBoolean(value);
    }

    public static void setOverride(String key, String value) {
        if (value == null) OVERRIDES.remove(key);
        else OVERRIDES.setProperty(key, value);
    }
}
