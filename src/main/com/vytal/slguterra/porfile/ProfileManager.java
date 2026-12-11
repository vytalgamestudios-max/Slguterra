package com.vytal.slugterra.profile;

import com.vytal.slugterra.database.DatabaseManager;
import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class ProfileManager {
    private final DatabaseManager database;
    public ProfileManager(DatabaseManager database) { this.database = database; }

    public CompletableFuture<PlayerProfile> loadOrCreate(UUID uuid, String name) {
        return CompletableFuture.supplyAsync(() -> {
            try (var con = database.connection()) {
                try (var insert = con.prepareStatement("INSERT INTO vs_profiles(uuid,player_name) VALUES(?,?) ON DUPLICATE KEY UPDATE player_name=VALUES(player_name)")) {
                    insert.setString(1, uuid.toString()); insert.setString(2, name); insert.executeUpdate();
                }
                try (var query = con.prepareStatement("SELECT p.player_name,p.player_level,p.experience,(SELECT COUNT(*) FROM vs_slugs s WHERE s.owner_uuid=p.uuid) slug_count FROM vs_profiles p WHERE p.uuid=?")) {
                    query.setString(1, uuid.toString());
                    try (var rs = query.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Profile missing after insert");
                        return new PlayerProfile(uuid, rs.getString(1), rs.getInt(2), rs.getLong(3), rs.getInt(4));
                    }
                }
            } catch (SQLException ex) { throw new IllegalStateException("Profile query failed", ex); }
        });
    }

    public CompletableFuture<Integer> countSlugs(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (var con = database.connection();
                 var ps = con.prepareStatement("SELECT COUNT(*) FROM vs_slugs WHERE owner_uuid=?")) {
                ps.setString(1, uuid.toString());
                try (var rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
            } catch (SQLException ex) { throw new IllegalStateException(ex); }
        });
    }
}
