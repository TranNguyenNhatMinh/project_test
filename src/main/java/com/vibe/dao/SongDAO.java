package com.vibe.dao;

import com.vibe.config.DatabaseConfig;
import com.vibe.model.Song;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SongDAO {

    private static final Logger log = LoggerFactory.getLogger(SongDAO.class);

    private Song mapRow(ResultSet rs) throws SQLException {
        Song s = new Song();
        s.setId(rs.getInt("id"));
        s.setAlbumId((Integer) rs.getObject("album_id"));
        s.setArtistId(rs.getInt("artist_id"));
        s.setTitle(rs.getString("title"));
        s.setDurationSeconds(rs.getInt("duration_seconds"));
        s.setFileUrl(rs.getString("file_url"));
        s.setCoverUrl(rs.getString("cover_url"));
        s.setTrackNumber((Integer) rs.getObject("track_number"));
        s.setPlayCount(rs.getLong("play_count"));
        s.setExplicit(rs.getBoolean("is_explicit"));
        s.setAvailable(rs.getBoolean("is_available"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) s.setCreatedAt(ca.toLocalDateTime());

        // Join columns — có thể null khi query không JOIN
        try { s.setArtistName(rs.getString("artist_name")); } catch (SQLException ignored) {}
        try { s.setAlbumTitle(rs.getString("album_title")); } catch (SQLException ignored) {}
        return s;
    }

    // Query với JOIN để lấy artist_name và album_title
    private static final String SELECT_WITH_JOIN = """
        SELECT s.*, u.display_name AS artist_name, a.title AS album_title
        FROM songs s
        JOIN users u ON u.id = s.artist_id
        LEFT JOIN albums a ON a.id = s.album_id
        WHERE s.deleted_at IS NULL
        """;

    public Optional<Song> findById(int id) {
        String sql = SELECT_WITH_JOIN + " AND s.id = ?";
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

    public List<Song> findByAlbumId(int albumId) {
        String sql = SELECT_WITH_JOIN + " AND s.album_id = ? ORDER BY s.track_number ASC";
        List<Song> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, albumId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findByAlbumId albumId={}", albumId, e);
        }
        return list;
    }

    public List<Song> findByArtistId(int artistId) {
        String sql = SELECT_WITH_JOIN + " AND s.artist_id = ? ORDER BY s.play_count DESC";
        List<Song> list = new ArrayList<>();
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

    public List<Song> findTopSongs(int limit) {
        String sql = SELECT_WITH_JOIN + " AND s.is_available = TRUE ORDER BY s.play_count DESC LIMIT ?";
        List<Song> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findTopSongs", e);
        }
        return list;
    }

    public List<Song> findAll(int limit) {
        String sql = SELECT_WITH_JOIN + " ORDER BY s.created_at DESC LIMIT ?";
        List<Song> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findAll", e);
        }
        return list;
    }

    public List<Song> findByPlaylistId(int playlistId) {
        String sql = """
            SELECT s.*, u.display_name AS artist_name, a.title AS album_title,
                   ps.position
            FROM songs s
            JOIN playlist_songs ps ON ps.song_id = s.id
            JOIN users u ON u.id = s.artist_id
            LEFT JOIN albums a ON a.id = s.album_id
            WHERE ps.playlist_id = ? AND s.deleted_at IS NULL
            ORDER BY ps.position ASC
            """;
        List<Song> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findByPlaylistId playlistId={}", playlistId, e);
        }
        return list;
    }

    public List<Song> findLikedSongs(int userId) {
        String sql = """
            SELECT s.*, u.display_name AS artist_name, a.title AS album_title
            FROM songs s
            JOIN liked_songs ls ON ls.song_id = s.id
            JOIN users u ON u.id = s.artist_id
            LEFT JOIN albums a ON a.id = s.album_id
            WHERE ls.user_id = ? AND s.deleted_at IS NULL
            ORDER BY ls.liked_at DESC
            """;
        List<Song> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findLikedSongs userId={}", userId, e);
        }
        return list;
    }

    public List<Song> search(String keyword) {
        String sql = SELECT_WITH_JOIN + """
             AND (s.title LIKE ? OR u.display_name LIKE ?)
             AND s.is_available = TRUE
             ORDER BY s.play_count DESC
             LIMIT 50
            """;
        List<Song> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("search keyword={}", keyword, e);
        }
        return list;
    }

    public boolean incrementPlayCount(int songId) {
        String sql = "UPDATE songs SET play_count = play_count + 1 WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, songId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("incrementPlayCount songId={}", songId, e);
        }
        return false;
    }

    public int save(Song song) {
        String sql = """
            INSERT INTO songs
              (album_id, artist_id, title, duration_seconds, file_url, cover_url,
               track_number, is_explicit, is_available)
            VALUES (?,?,?,?,?,?,?,?,?)
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (song.getAlbumId() != null) ps.setInt(1, song.getAlbumId()); else ps.setNull(1, Types.INTEGER);
            ps.setInt(2, song.getArtistId());
            ps.setString(3, song.getTitle());
            ps.setInt(4, song.getDurationSeconds());
            ps.setString(5, song.getFileUrl());
            ps.setString(6, song.getCoverUrl());
            if (song.getTrackNumber() != null) ps.setInt(7, song.getTrackNumber()); else ps.setNull(7, Types.SMALLINT);
            ps.setBoolean(8, song.isExplicit());
            ps.setBoolean(9, song.isAvailable());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            log.error("save song={}", song.getTitle(), e);
        }
        return -1;
    }

    public boolean update(Song song) {
        String sql = """
            UPDATE songs SET album_id=?, title=?, duration_seconds=?, file_url=?, cover_url=?,
              track_number=?, is_explicit=?, is_available=?
            WHERE id=? AND artist_id=? AND deleted_at IS NULL
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (song.getAlbumId() != null) ps.setInt(1, song.getAlbumId()); else ps.setNull(1, Types.INTEGER);
            ps.setString(2, song.getTitle());
            ps.setInt(3, song.getDurationSeconds());
            ps.setString(4, song.getFileUrl());
            ps.setString(5, song.getCoverUrl());
            if (song.getTrackNumber() != null) ps.setInt(6, song.getTrackNumber()); else ps.setNull(6, Types.SMALLINT);
            ps.setBoolean(7, song.isExplicit());
            ps.setBoolean(8, song.isAvailable());
            ps.setInt(9, song.getId());
            ps.setInt(10, song.getArtistId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("update songId={}", song.getId(), e);
        }
        return false;
    }

    public boolean setAvailable(int songId, boolean available) {
        String sql = "UPDATE songs SET is_available=? WHERE id=? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt(2, songId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("setAvailable songId={}", songId, e);
        }
        return false;
    }

    public boolean toggleLike(int userId, int songId) {
        String check = "SELECT 1 FROM liked_songs WHERE user_id=? AND song_id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(check)) {
            ps.setInt(1, userId);
            ps.setInt(2, songId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Đã like → unlike
                    return unlike(conn, userId, songId);
                } else {
                    return like(conn, userId, songId);
                }
            }
        } catch (SQLException e) {
            log.error("toggleLike userId={} songId={}", userId, songId, e);
        }
        return false;
    }

    private boolean like(Connection conn, int userId, int songId) throws SQLException {
        String sql = "INSERT INTO liked_songs (user_id, song_id) VALUES (?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, songId);
            return ps.executeUpdate() > 0;
        }
    }

    private boolean unlike(Connection conn, int userId, int songId) throws SQLException {
        String sql = "DELETE FROM liked_songs WHERE user_id=? AND song_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, songId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isLiked(int userId, int songId) {
        String sql = "SELECT 1 FROM liked_songs WHERE user_id=? AND song_id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, songId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            log.error("isLiked", e);
        }
        return false;
    }

    public boolean softDelete(int songId) {
        String sql = "UPDATE songs SET deleted_at=CURRENT_TIMESTAMP WHERE id=? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, songId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("softDelete songId={}", songId, e);
        }
        return false;
    }
}
