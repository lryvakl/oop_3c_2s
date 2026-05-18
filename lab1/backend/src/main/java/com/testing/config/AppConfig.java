package com.testing.config;

import java.io.IOException;
import java.util.Properties;

public final class AppConfig {
    private static final Properties P = new Properties();
    static {
        try (var in = AppConfig.class.getClassLoader().getResourceAsStream("app.properties")) {
            P.load(in);
        } catch (IOException e) { throw new ExceptionInInitializerError(e); }
    }
    private AppConfig() {}
    public static String get(String k) {
        String env = System.getenv(k.toUpperCase().replace('.', '_'));
        return env != null ? env : P.getProperty(k);
    }
    public static int getInt(String k) { return Integer.parseInt(get(k)); }
}
