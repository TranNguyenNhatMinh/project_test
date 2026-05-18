package com.vibe.dao;

import com.vibe.config.DatabaseConfig;
import com.vibe.model.User;
import com.vibe.model.enums.SubscriptionType;
import com.vibe.model.enums.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {

    private static final Logger log = LoggerFactory.getLogger(UserDAO.class);

    // ── Mapping ───────────────────────────────────────────────
    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(UserRole.from(rs.getString("role")));
        u.setDisplayName(rs.getString("display_name"));
        u.setAvatarUrl(rs.getString("avatar_url"));

        Date bd = rs.getDate("birth_date");
        if (bd != null) u.setBirthDate(bd.toLocalDate());

        u.setSubscriptionType(SubscriptionType.from(rs.getString("subscription_type")));
        u.setArtistBio(rs.getString("artist_bio"));
        u.setMonthlyListeners(rs.getInt("monthly_listeners"));
        u.setVerified(rs.getBoolean("is_verified"));
        u.setActive(rs.getBoolean("is_active"));

        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) u.setCreatedAt(ca.toLocalDateTime());

        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) u.setUpdatedAt(ua.toLocalDateTime());

        return u;
    }

    // ── CRUD ─────────────────────────────────────────────────

    public Optional<User> findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ? AND deleted_at IS NULL";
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

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findByEmail email={}", email, e);
        }
        return Optional.empty();
    }

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findByUsername username={}", username, e);
        }
        return Optional.empty();
    }

    /** Tìm theo email hoặc username (dùng cho login) */
    public Optional<User> findByEmailOrUsername(String identifier) {
        String sql = "SELECT * FROM users WHERE (email = ? OR username = ?) AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identifier);
            ps.setString(2, identifier);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findByEmailOrUsername identifier={}", identifier, e);
        }
        return Optional.empty();
    }

    public List<User> findAllArtists() {
        String sql = "SELECT * FROM users WHERE role = 'artist' AND deleted_at IS NULL ORDER BY monthly_listeners DESC";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            log.error("findAllArtists", e);
        }
        return list;
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM users WHERE deleted_at IS NULL ORDER BY created_at DESC";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            log.error("findAll", e);
        }
        return list;
    }

    public boolean setArtistVerified(int userId, boolean verified) {
        String sql = """
            UPDATE users SET is_verified=?, is_active=TRUE, updated_at=CURRENT_TIMESTAMP
            WHERE id=? AND role='artist' AND deleted_at IS NULL
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, verified);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("setArtistVerified userId={}", userId, e);
        }
        return false;
    }

    public boolean setActive(int userId, boolean active) {
        String sql = "UPDATE users SET is_active=?, updated_at=CURRENT_TIMESTAMP WHERE id=? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("setActive userId={}", userId, e);
        }
        return false;
    }

    public List<User> searchByDisplayName(String keyword) {
        String sql = "SELECT * FROM users WHERE display_name LIKE ? AND deleted_at IS NULL ORDER BY display_name";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("searchByDisplayName keyword={}", keyword, e);
        }
        return list;
    }

    public int save(User user) {
        String sql = """
            INSERT INTO users
              (username, email, password_hash, role, display_name, avatar_url,
               birth_date, subscription_type, artist_bio, is_verified, is_active)
            VALUES (?,?,?,?,?,?,?,?,?,?,?)
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getDisplayName());
            ps.setString(6, user.getAvatarUrl());
            ps.setDate(7, user.getBirthDate() != null ? Date.valueOf(user.getBirthDate()) : null);
            ps.setString(8, user.getSubscriptionType().name());
            ps.setString(9, user.getArtistBio());
            ps.setBoolean(10, user.isVerified());
            ps.setBoolean(11, user.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            log.error("save user={}", user.getUsername(), e);
        }
        return -1;
    }

    public boolean update(User user) {
        String sql = """
            UPDATE users SET display_name=?, avatar_url=?, birth_date=?,
              subscription_type=?, artist_bio=?, is_active=?, is_verified=?,
              monthly_listeners=?, updated_at=CURRENT_TIMESTAMP
            WHERE id=? AND deleted_at IS NULL
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getDisplayName());
            ps.setString(2, user.getAvatarUrl());
            ps.setDate(3, user.getBirthDate() != null ? Date.valueOf(user.getBirthDate()) : null);
            ps.setString(4, user.getSubscriptionType().name());
            ps.setString(5, user.getArtistBio());
            ps.setBoolean(6, user.isActive());
            ps.setBoolean(7, user.isVerified());
            ps.setInt(8, user.getMonthlyListeners());
            ps.setInt(9, user.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("update user id={}", user.getId(), e);
        }
        return false;
    }

    public boolean updatePassword(int userId, String newHash) {
        String sql = "UPDATE users SET password_hash=?, updated_at=CURRENT_TIMESTAMP WHERE id=? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("updatePassword userId={}", userId, e);
        }
        return false;
    }

    /** Soft delete — không xóa thật */
    public boolean softDelete(int userId) {
        String sql = "UPDATE users SET deleted_at=CURRENT_TIMESTAMP WHERE id=? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("softDelete userId={}", userId, e);
        }
        return false;
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE email=? AND deleted_at IS NULL LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            log.error("existsByEmail", e);
        }
        return false;
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT 1 FROM users WHERE username=? AND deleted_at IS NULL LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            log.error("existsByUsername", e);
        }
        return false;
    }

    public boolean updateLastLogin(int userId) {
        String sql = "UPDATE users SET last_login_at = NOW() WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.debug("updateLastLogin skipped userId={} — {}", userId, e.getMessage());
        }
        return false;
    }

    public boolean followArtist(int userId, int artistId) {
        String sql = "INSERT IGNORE INTO user_artist_follows (user_id, artist_id) VALUES (?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, artistId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            log.error("followArtist userId={} artistId={}", userId, artistId, e);
        }
        return false;
    }

    public boolean unfollowArtist(int userId, int artistId) {
        String sql = "DELETE FROM user_artist_follows WHERE user_id=? AND artist_id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, artistId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            log.error("unfollowArtist userId={} artistId={}", userId, artistId, e);
        }
        return false;
    }

    public List<User> findFollowedArtists(int userId) {
        String sql = """
            SELECT u.*
            FROM users u
            JOIN user_artist_follows f ON f.artist_id = u.id
            WHERE f.user_id=? AND u.role='artist' AND u.deleted_at IS NULL
            ORDER BY f.followed_at DESC
            """;
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findFollowedArtists userId={}", userId, e);
        }
        return list;
    }
}
