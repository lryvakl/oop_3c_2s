package com.testing.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;

public final class ConnectionPool {
    private static volatile ConnectionPool instance;
    private final HikariDataSource ds;

    private ConnectionPool() {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(AppConfig.get("db.url"));
        cfg.setUsername(AppConfig.get("db.user"));
        cfg.setPassword(AppConfig.get("db.password"));
        cfg.setMaximumPoolSize(10);
        cfg.setDriverClassName("org.postgresql.Driver");
        this.ds = new HikariDataSource(cfg);
    }

    public static ConnectionPool getInstance() {
        ConnectionPool ref = instance;
        if (ref == null) {
            synchronized (ConnectionPool.class) {
                ref = instance;
                if (ref == null) instance = ref = new ConnectionPool();
            }
        }
        return ref;
    }

    public DataSource ds() { return ds; }
}
