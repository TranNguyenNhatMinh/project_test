package com.vibe.dao;

import com.vibe.config.DatabaseConfig;
import com.vibe.model.Genre;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GenreDAO {

    private static final Logger log = LoggerFactory.getLogger(GenreDAO.class);

    private Genre mapRow(ResultSet rs) throws SQLException {
        return new Genre(rs.getInt("id"), rs.getString("name"), rs.getString("slug"));
    }

    public List<Genre> findAll() {
        String sql = "SELECT * FROM genres ORDER BY name";
        List<Genre> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            log.error("findAll", e);
        }
        return list;
    }

    public Optional<Genre> findById(int id) {
        String sql = "SELECT * FROM genres WHERE id = ?";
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

    public List<Genre> findBySongId(int songId) {
        String sql = """
            SELECT g.* FROM genres g
            JOIN song_genres sg ON sg.genre_id = g.id
            WHERE sg.song_id = ?
            ORDER BY g.name
            """;
        List<Genre> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, songId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("findBySongId songId={}", songId, e);
        }
        return list;
    }

    public int save(Genre genre) {
        String sql = "INSERT INTO genres (name, slug) VALUES (?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, genre.getName());
            ps.setString(2, genre.getSlug());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            log.error("save genre={}", genre.getName(), e);
        }
        return -1;
    }
}
