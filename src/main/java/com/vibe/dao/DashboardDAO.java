package com.vibe.dao;

import com.vibe.config.DatabaseConfig;
import com.vibe.model.DashboardStats;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {
    private static final Logger log = LoggerFactory.getLogger(DashboardDAO.class);
    public static final double REVENUE_PER_PLAY = 0.003;

    public DashboardStats findAdminStats() {
        DashboardStats stats = new DashboardStats();
        stats.setUserCount(count("SELECT COUNT(*) FROM users WHERE role='user' AND deleted_at IS NULL"));
        stats.setArtistCount(count("SELECT COUNT(*) FROM users WHERE role='artist' AND deleted_at IS NULL"));
        stats.setSongCount(count("SELECT COUNT(*) FROM songs WHERE deleted_at IS NULL"));
        stats.setAlbumCount(count("SELECT COUNT(*) FROM albums WHERE deleted_at IS NULL"));
        stats.setPlaylistCount(count("SELECT COUNT(*) FROM playlists WHERE deleted_at IS NULL"));
        long plays = sum("SELECT COALESCE(SUM(play_count),0) FROM songs WHERE deleted_at IS NULL");
        stats.setTotalPlays(plays);
        stats.setRevenue(plays * REVENUE_PER_PLAY);
        return stats;
    }

    public DashboardStats findArtistStats(int artistId) {
        DashboardStats stats = new DashboardStats();
        stats.setSongCount(count("SELECT COUNT(*) FROM songs WHERE artist_id=? AND deleted_at IS NULL", artistId));
        stats.setAlbumCount(count("SELECT COUNT(*) FROM albums WHERE artist_id=? AND deleted_at IS NULL", artistId));
        long plays = sum("SELECT COALESCE(SUM(play_count),0) FROM songs WHERE artist_id=? AND deleted_at IS NULL", artistId);
        stats.setTotalPlays(plays);
        stats.setRevenue(plays * REVENUE_PER_PLAY);
        return stats;
    }

    private int count(String sql, Object... params) {
        return (int) sum(sql, params);
    }

    private long sum(String sql, Object... params) {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            log.error("dashboard query failed: {}", sql, e);
        }
        return 0;
    }
}
