package com.vibe.dao;

import com.vibe.config.DatabaseConfig;
import com.vibe.model.Album;
import com.vibe.model.enums.AlbumType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AlbumDAO {

    private static final Logger log = LoggerFactory.getLogger(AlbumDAO.class);

    private Album mapRow(ResultSet rs) throws SQLException {
        Album a = new Album();
        a.setId(rs.getInt("id"));
        a.setArtistId(rs.getInt("artist_id"));
        a.setTitle(rs.getString("title"));
        a.setCoverUrl(rs.getString("cover_url"));
        a.setAlbumType(AlbumType.from(rs.getString("album_type")));
        Date rd = rs.getDate("release_date");
        if (rd != null) a.setReleaseDate(rd.toLocalDate());
        a.setTotalTracks(rs.getInt("total_tracks"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) a.setCreatedAt(ca.toLocalDateTime());
        try { a.setArtistName(rs.getString("artist_name")); } catch (SQLException ignored) {}
        return a;
    }

    private static final String SELECT_WITH_JOIN = """
        SELECT al.*, u.display_name AS artist_name
        FROM albums al
        JOIN users u ON u.id = al.artist_id
        WHERE al.deleted_at IS NULL
        """;

    public Optional<Album> findById(int id) {
        String sql = SELECT_WITH_JOIN + " AND al.id = ?";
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

    public List<Album> findByArtistId(int artistId) {
        String sql = SELECT_WITH_JOIN + " AND al.artist_id = ? ORDER BY al.release_date DESC";
        List<Album> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, artistId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findByArtistId artistId={}", artistId, e);
        }
        return list;
    }

    public List<Album> findRecent(int limit) {
        String sql = SELECT_WITH_JOIN + " ORDER BY al.release_date DESC LIMIT ?";
        List<Album> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findRecent", e);
        }
        return list;
    }

    public List<Album> search(String keyword) {
        String sql = SELECT_WITH_JOIN + " AND al.title LIKE ? ORDER BY al.release_date DESC LIMIT 50";
        List<Album> list = new ArrayList<>();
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

    public int save(Album album) {
        String sql = """
            INSERT INTO albums (artist_id, title, cover_url, album_type, release_date, total_tracks)
            VALUES (?,?,?,?,?,?)
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, album.getArtistId());
            ps.setString(2, album.getTitle());
            ps.setString(3, album.getCoverUrl());
            ps.setString(4, album.getAlbumType().name());
            ps.setDate(5, album.getReleaseDate() != null ? Date.valueOf(album.getReleaseDate()) : null);
            ps.setInt(6, album.getTotalTracks());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            log.error("save album={}", album.getTitle(), e);
        }
        return -1;
    }

    public boolean update(Album album) {
        String sql = """
            UPDATE albums SET title=?, cover_url=?, album_type=?, release_date=?, total_tracks=?
            WHERE id=? AND artist_id=? AND deleted_at IS NULL
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, album.getTitle());
            ps.setString(2, album.getCoverUrl());
            ps.setString(3, album.getAlbumType().name());
            ps.setDate(4, album.getReleaseDate() != null ? Date.valueOf(album.getReleaseDate()) : null);
            ps.setInt(5, album.getTotalTracks());
            ps.setInt(6, album.getId());
            ps.setInt(7, album.getArtistId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("update albumId={}", album.getId(), e);
        }
        return false;
    }

    public boolean softDelete(int albumId) {
        String sql = "UPDATE albums SET deleted_at=CURRENT_TIMESTAMP WHERE id=? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, albumId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("softDelete albumId={}", albumId, e);
        }
        return false;
    }
}
