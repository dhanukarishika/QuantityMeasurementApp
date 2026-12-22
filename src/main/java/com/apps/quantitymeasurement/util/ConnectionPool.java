package com.apps.quantitymeasurement.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

/** Bounded, thread-safe HikariCP JDBC pool; use try-with-resources for connections. */
public final class ConnectionPool implements AutoCloseable {
    private final HikariDataSource source;

    public ConnectionPool(ApplicationConfig config) {
        this(config.jdbcUrl(), config.username(), config.password(),
                config.maxPool(), config.minPool(), config.timeoutMs());
    }
    public ConnectionPool(String url, String username, String password,
                          int maxPool, int minPool, long timeoutMs) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(maxPool);
        config.setMinimumIdle(minPool);
        config.setConnectionTimeout(timeoutMs);
        config.setPoolName("QuantityMeasurementPool");
        source = new HikariDataSource(config);
    }

    public Connection getConnection() throws SQLException { return source.getConnection(); }
    public String getStatistics() {
        return "active=" + source.getHikariPoolMXBean().getActiveConnections()
                + ", idle=" + source.getHikariPoolMXBean().getIdleConnections()
                + ", total=" + source.getHikariPoolMXBean().getTotalConnections();
    }
    @Override public void close() { source.close(); }
}
