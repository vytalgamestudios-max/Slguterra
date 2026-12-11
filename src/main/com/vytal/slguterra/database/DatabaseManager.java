package com.vytal.slugterra.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.vytal.slugterra.VytalSlugterra;
import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseManager {
    private final VytalSlugterra plugin;
    private HikariDataSource pool;
    public DatabaseManager(VytalSlugterra plugin) { this.plugin = plugin; }

    public void connect() throws SQLException {
        var c = plugin.getConfig();
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl("jdbc:mysql://" + c.getString("database.host") + ":" +
            c.getInt("database.port") + "/" + c.getString("database.name") +
            "?useUnicode=true&characterEncoding=utf8&useSSL=" + c.getBoolean("database.use-ssl") +
            "&serverTimezone=UTC");
        cfg.setUsername(c.getString("database.username"));
        cfg.setPassword(c.getString("database.password"));
        cfg.setMaximumPoolSize(Math.max(2, c.getInt("database.pool-size", 10)));
        cfg.setPoolName("VytalSlugterra-MySQL");
        pool = new HikariDataSource(cfg);
        try (Connection con = pool.getConnection(); var st = con.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS vs_profiles (uuid CHAR(36) PRIMARY KEY, player_name VARCHAR(16) NOT NULL, player_level INT NOT NULL DEFAULT 1, experience BIGINT NOT NULL DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP) ENGINE=InnoDB");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS vs_slugs (id CHAR(36) PRIMARY KEY, owner_uuid CHAR(36) NOT NULL, species VARCHAR(64) NOT NULL, slug_level INT NOT NULL DEFAULT 1, experience BIGINT NOT NULL DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, INDEX idx_owner(owner_uuid), CONSTRAINT fk_slug_owner FOREIGN KEY(owner_uuid) REFERENCES vs_profiles(uuid) ON DELETE CASCADE) ENGINE=InnoDB");
        }
    }
    public Connection connection() throws SQLException {
        if (pool == null || pool.isClosed()) throw new SQLException("MySQL pool unavailable");
        return pool.getConnection();
    }
    public void close() { if (pool != null && !pool.isClosed()) pool.close(); }
}
