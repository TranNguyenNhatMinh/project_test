-- VIBE Database Schema
-- MySQL 8.0+
-- Tạo database và chọn database

CREATE DATABASE IF NOT EXISTS doan2
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE doan2;

-- ============================================================
-- ENUMS (MySQL native)
-- ============================================================

-- ============================================================
-- TABLE: users
-- Lưu tất cả loại tài khoản: admin, artist, user thường
-- deleted_at dùng cho soft delete
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id              INT             NOT NULL AUTO_INCREMENT,
    username        VARCHAR(50)     NOT NULL,
    email           VARCHAR(255)    NOT NULL,
    password_hash   VARCHAR(255)    NOT NULL,
    role            ENUM('admin','artist','user') NOT NULL DEFAULT 'user',
    display_name    VARCHAR(255),
    avatar_url      VARCHAR(500),
    birth_date      DATE,
    subscription_type ENUM('free','premium') NOT NULL DEFAULT 'free',
    -- Chỉ dùng khi role = artist
    artist_bio      TEXT,
    monthly_listeners INT           NOT NULL DEFAULT 0,
    is_verified     BOOLEAN         NOT NULL DEFAULT FALSE,
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    last_login_at   DATETIME        NULL DEFAULT NULL,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at      DATETIME        NULL DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_username (username),
    UNIQUE KEY uq_email (email),
    INDEX idx_role (role),
    INDEX idx_display_name (display_name),
    INDEX idx_deleted_at (deleted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS last_login_at DATETIME NULL DEFAULT NULL AFTER is_active;

-- ============================================================
-- TABLE: user_artist_follows
-- User theo dõi artist
-- ============================================================
CREATE TABLE IF NOT EXISTS user_artist_follows (
    user_id     INT         NOT NULL COMMENT 'Follower user id',
    artist_id   INT         NOT NULL COMMENT 'Must reference users.id where role = artist',
    followed_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, artist_id),
    INDEX idx_artist_id (artist_id),
    CONSTRAINT fk_uaf_user   FOREIGN KEY (user_id)   REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_uaf_artist FOREIGN KEY (artist_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: genres
-- ============================================================
CREATE TABLE IF NOT EXISTS genres (
    id      INT             NOT NULL AUTO_INCREMENT,
    name    VARCHAR(100)    NOT NULL,
    slug    VARCHAR(100)    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_genre_name (name),
    UNIQUE KEY uq_genre_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: albums
-- ============================================================
CREATE TABLE IF NOT EXISTS albums (
    id          INT             NOT NULL AUTO_INCREMENT,
    artist_id   INT             NOT NULL COMMENT 'References users.id where role = artist',
    title       VARCHAR(255)    NOT NULL,
    cover_url   VARCHAR(500),
    album_type  ENUM('album','single','ep','compilation') NOT NULL DEFAULT 'album',
    release_date DATE,
    total_tracks SMALLINT       NOT NULL DEFAULT 0,
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at  DATETIME        NULL DEFAULT NULL,
    PRIMARY KEY (id),
    INDEX idx_artist_id (artist_id),
    INDEX idx_release_date (release_date),
    INDEX idx_deleted_at (deleted_at),
    CONSTRAINT fk_album_artist FOREIGN KEY (artist_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: songs
-- ============================================================
CREATE TABLE IF NOT EXISTS songs (
    id               INT             NOT NULL AUTO_INCREMENT,
    album_id         INT,
    artist_id        INT             NOT NULL COMMENT 'Main artist',
    title            VARCHAR(255)    NOT NULL,
    duration_seconds SMALLINT        NOT NULL DEFAULT 0,
    file_url         VARCHAR(500)    NOT NULL,
    cover_url        VARCHAR(500),
    track_number     SMALLINT,
    play_count       BIGINT          NOT NULL DEFAULT 0,
    is_explicit      BOOLEAN         NOT NULL DEFAULT FALSE,
    is_available     BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at       DATETIME        NULL DEFAULT NULL,
    PRIMARY KEY (id),
    INDEX idx_album_id (album_id),
    INDEX idx_artist_id (artist_id),
    INDEX idx_play_count (play_count),
    INDEX idx_album_track (album_id, track_number),
    INDEX idx_deleted_at (deleted_at),
    CONSTRAINT fk_song_album  FOREIGN KEY (album_id)  REFERENCES albums(id) ON DELETE SET NULL,
    CONSTRAINT fk_song_artist FOREIGN KEY (artist_id) REFERENCES users(id)  ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: song_artists
-- Các artist tham gia vào một bài hát (featured, producer...)
-- ============================================================
CREATE TABLE IF NOT EXISTS song_artists (
    song_id   INT   NOT NULL,
    artist_id INT   NOT NULL COMMENT 'References users.id where role = artist',
    role      ENUM('main','featured','producer','remixer') NOT NULL DEFAULT 'featured',
    PRIMARY KEY (song_id, artist_id),
    INDEX idx_artist_id (artist_id),
    CONSTRAINT fk_sa_song   FOREIGN KEY (song_id)   REFERENCES songs(id) ON DELETE CASCADE,
    CONSTRAINT fk_sa_artist FOREIGN KEY (artist_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: song_genres
-- ============================================================
CREATE TABLE IF NOT EXISTS song_genres (
    song_id  INT NOT NULL,
    genre_id INT NOT NULL,
    PRIMARY KEY (song_id, genre_id),
    INDEX idx_genre_id (genre_id),
    CONSTRAINT fk_sg_song  FOREIGN KEY (song_id)  REFERENCES songs(id)  ON DELETE CASCADE,
    CONSTRAINT fk_sg_genre FOREIGN KEY (genre_id) REFERENCES genres(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: playlists
-- ============================================================
CREATE TABLE IF NOT EXISTS playlists (
    id          INT             NOT NULL AUTO_INCREMENT,
    user_id     INT             NOT NULL,
    title       VARCHAR(255)    NOT NULL,
    description TEXT,
    cover_url   VARCHAR(500),
    is_public   BOOLEAN         NOT NULL DEFAULT TRUE,
    total_songs SMALLINT        NOT NULL DEFAULT 0,
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at  DATETIME        NULL DEFAULT NULL,
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id),
    INDEX idx_is_public (is_public),
    INDEX idx_deleted_at (deleted_at),
    CONSTRAINT fk_playlist_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: playlist_songs
-- ============================================================
CREATE TABLE IF NOT EXISTS playlist_songs (
    playlist_id INT      NOT NULL,
    song_id     INT      NOT NULL,
    position    SMALLINT NOT NULL DEFAULT 0,
    added_by    INT      COMMENT 'References users.id',
    added_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (playlist_id, song_id),
    INDEX idx_song_id (song_id),
    CONSTRAINT fk_ps_playlist FOREIGN KEY (playlist_id) REFERENCES playlists(id) ON DELETE CASCADE,
    CONSTRAINT fk_ps_song     FOREIGN KEY (song_id)     REFERENCES songs(id)     ON DELETE CASCADE,
    CONSTRAINT fk_ps_added_by FOREIGN KEY (added_by)    REFERENCES users(id)     ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: liked_songs
-- ============================================================
CREATE TABLE IF NOT EXISTS liked_songs (
    user_id  INT      NOT NULL,
    song_id  INT      NOT NULL,
    liked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, song_id),
    INDEX idx_song_id (song_id),
    CONSTRAINT fk_ls_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ls_song FOREIGN KEY (song_id) REFERENCES songs(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: play_history
-- ============================================================
CREATE TABLE IF NOT EXISTS play_history (
    id             BIGINT   NOT NULL AUTO_INCREMENT,
    user_id        INT      NOT NULL,
    song_id        INT      NOT NULL,
    played_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    seconds_played SMALLINT NOT NULL DEFAULT 0,
    device_type    ENUM('desktop','mobile','web','tv'),
    PRIMARY KEY (id),
    INDEX idx_user_played (user_id, played_at),
    INDEX idx_song_id (song_id),
    CONSTRAINT fk_ph_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ph_song FOREIGN KEY (song_id) REFERENCES songs(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: liked_albums
-- ============================================================
CREATE TABLE IF NOT EXISTS liked_albums (
    user_id  INT      NOT NULL,
    album_id INT      NOT NULL,
    saved_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, album_id),
    INDEX idx_album_id (album_id),
    CONSTRAINT fk_la_user  FOREIGN KEY (user_id)  REFERENCES users(id)  ON DELETE CASCADE,
    CONSTRAINT fk_la_album FOREIGN KEY (album_id) REFERENCES albums(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: user_playlist_follows
-- ============================================================
CREATE TABLE IF NOT EXISTS user_playlist_follows (
    user_id     INT      NOT NULL,
    playlist_id INT      NOT NULL,
    followed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, playlist_id),
    INDEX idx_playlist_id (playlist_id),
    CONSTRAINT fk_upf_user     FOREIGN KEY (user_id)     REFERENCES users(id)     ON DELETE CASCADE,
    CONSTRAINT fk_upf_playlist FOREIGN KEY (playlist_id) REFERENCES playlists(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLE: reports
-- User/admin moderation reports
-- ============================================================
CREATE TABLE IF NOT EXISTS reports (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    reporter_id INT        NULL,
    target_type ENUM('song','album','playlist','user') NOT NULL,
    target_id   INT        NOT NULL,
    reason      VARCHAR(255) NOT NULL,
    status      ENUM('open','reviewing','resolved','dismissed') NOT NULL DEFAULT 'open',
    created_at  DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at DATETIME   NULL DEFAULT NULL,
    PRIMARY KEY (id),
    INDEX idx_report_status (status),
    INDEX idx_report_target (target_type, target_id),
    CONSTRAINT fk_report_reporter FOREIGN KEY (reporter_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
