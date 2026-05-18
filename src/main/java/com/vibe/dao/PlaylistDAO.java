package com.vibe.dao;

import com.vibe.config.DatabaseConfig;
import com.vibe.model.Playlist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlaylistDAO {

    private static final Logger log = LoggerFactory.getLogger(PlaylistDAO.class);

    private Playlist mapRow(ResultSet rs) throws SQLException {
        Playlist p = new Playlist();
        p.setId(rs.getInt("id"));
        p.setUserId(rs.getInt("user_id"));
        p.setTitle(rs.getString("title"));
        p.setDescription(rs.getString("description"));
        p.setCoverUrl(rs.getString("cover_url"));
        p.setPublic(rs.getBoolean("is_public"));
        p.setTotalSongs(rs.getInt("total_songs"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) p.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) p.setUpdatedAt(ua.toLocalDateTime());
        try { p.setOwnerName(rs.getString("owner_name")); } catch (SQLException ignored) {}
        return p;
    }

    private static final String SELECT_WITH_JOIN = """
        SELECT pl.*, u.display_name AS owner_name
        FROM playlists pl
        JOIN users u ON u.id = pl.user_id
        WHERE pl.deleted_at IS NULL
        """;

    public Optional<Playlist> findById(int id) {
        String sql = SELECT_WITH_JOIN + " AND pl.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findById id={}", id, e);
        }
        return Optional.empty();
    }

    public List<Playlist> findByUserId(int userId) {
        String sql = SELECT_WITH_JOIN + " AND pl.user_id = ? ORDER BY pl.updated_at DESC";
        List<Playlist> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findByUserId userId={}", userId, e);
        }
        return list;
    }

    public List<Playlist> findPublic(int limit) {
        String sql = SELECT_WITH_JOIN + " AND pl.is_public = TRUE ORDER BY pl.updated_at DESC LIMIT ?";
        List<Playlist> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findPublic", e);
        }
        return list;
    }

    public List<Playlist> search(String keyword) {
        String sql = SELECT_WITH_JOIN + " AND pl.title LIKE ? AND pl.is_public = TRUE ORDER BY pl.total_songs DESC LIMIT 50";
        List<Playlist> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("search keyword={}", keyword, e);
        }
        return list;
    }

    public int save(Playlist playlist) {
        String sql = """
            INSERT INTO playlists (user_id, title, description, cover_url, is_public)
            VALUES (?,?,?,?,?)
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, playlist.getUserId());
            ps.setString(2, playlist.getTitle());
            ps.setString(3, playlist.getDescription());
            ps.setString(4, playlist.getCoverUrl());
            ps.setBoolean(5, playlist.isPublic());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            log.error("save playlist={}", playlist.getTitle(), e);
        }
        return -1;
    }

    public boolean update(Playlist playlist) {
        String sql = """
            UPDATE playlists SET title=?, description=?, cover_url=?, is_public=?,
              updated_at=CURRENT_TIMESTAMP
            WHERE id=? AND deleted_at IS NULL
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, playlist.getTitle());
            ps.setString(2, playlist.getDescription());
            ps.setString(3, playlist.getCoverUrl());
            ps.setBoolean(4, playlist.isPublic());
            ps.setInt(5, playlist.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("update playlist id={}", playlist.getId(), e);
        }
        return false;
    }

    public boolean addSong(int playlistId, int songId, int addedBy) {
        // Lấy vị trí tiếp theo trong playlist
        String maxPos = "SELECT COALESCE(MAX(position),0)+1 FROM playlist_songs WHERE playlist_id=?";
        String insert = "INSERT INTO playlist_songs (playlist_id, song_id, position, added_by) VALUES (?,?,?,?)";
        String incr   = "UPDATE playlists SET total_songs=total_songs+1, updated_at=CURRENT_TIMESTAMP WHERE id=?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            int pos;
            try (PreparedStatement ps = conn.prepareStatement(maxPos)) {
                ps.setInt(1, playlistId);
                try (ResultSet rs = ps.executeQuery()) {
                    pos = rs.next() ? rs.getInt(1) : 1;
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                ps.setInt(1, playlistId);
                ps.setInt(2, songId);
                ps.setInt(3, pos);
                ps.setInt(4, addedBy);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(incr)) {
                ps.setInt(1, playlistId);
                ps.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            log.error("addSong playlistId={} songId={}", playlistId, songId, e);
        }
        return false;
    }

    public boolean removeSong(int playlistId, int songId) {
        String del  = "DELETE FROM playlist_songs WHERE playlist_id=? AND song_id=?";
        String decr = "UPDATE playlists SET total_songs=GREATEST(0,total_songs-1), updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(del)) {
                ps.setInt(1, playlistId);
                ps.setInt(2, songId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(decr)) {
                ps.setInt(1, playlistId);
                ps.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            log.error("removeSong playlistId={} songId={}", playlistId, songId, e);
        }
        return false;
    }

    public boolean softDelete(int playlistId) {
        String sql = "UPDATE playlists SET deleted_at=CURRENT_TIMESTAMP WHERE id=? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("softDelete playlistId={}", playlistId, e);
        }
        return false;
    }
}
