package com.apps.quantitymeasurement.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Loads classpath defaults, allowing JVM properties and environment overrides. */
public final class ApplicationConfig {
    private final Properties defaults = new Properties();

    public ApplicationConfig() {
        try (InputStream in = ApplicationConfig.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in != null) defaults.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load application.properties", e);
        }
    }

    public String get(String key, String fallback) {
        String sys = System.getProperty(key);
        if (sys != null) return sys;
        String env = System.getenv(key.toUpperCase(java.util.Locale.ROOT).replace('.', '_'));
        return env != null ? env : defaults.getProperty(key, fallback);
    }

    public String repositoryType() { return get("quantity.repository", "database"); }
    public String jdbcUrl() { return get("quantity.db.url", "jdbc:h2:mem:quantity_default"); }
    public String username() { return get("quantity.db.username", "sa"); }
    public String password() { return get("quantity.db.password", ""); }
    public int maxPool() { return Integer.parseInt(get("quantity.db.pool.maximum", "5")); }
    public int minPool() { return Integer.parseInt(get("quantity.db.pool.minimum", "1")); }
    public long timeoutMs() { return Long.parseLong(get("quantity.db.pool.timeoutMs", "30000")); }
}
