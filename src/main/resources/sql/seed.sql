-- VIBE Seed Data
-- Mật khẩu mặc định cho tất cả tài khoản: Vibe@2024
-- BCrypt hash (work factor 12) của "Vibe@2024" — tạo bởi jBCrypt:
-- Chạy SeedRunner.java để tự động hash và insert nếu cần thay đổi mật khẩu

USE doan2;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE reports;
TRUNCATE TABLE user_playlist_follows;
TRUNCATE TABLE liked_albums;
TRUNCATE TABLE play_history;
TRUNCATE TABLE liked_songs;
TRUNCATE TABLE playlist_songs;
TRUNCATE TABLE playlists;
TRUNCATE TABLE song_genres;
TRUNCATE TABLE song_artists;
TRUNCATE TABLE songs;
TRUNCATE TABLE albums;
TRUNCATE TABLE user_artist_follows;
TRUNCATE TABLE genres;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- GENRES (5 thể loại)
-- ============================================================
INSERT INTO genres (id, name, slug) VALUES
(1, 'Pop',        'pop'),
(2, 'Hip-Hop',    'hip-hop'),
(3, 'R&B',        'rnb'),
(4, 'Electronic', 'electronic'),
(5, 'Indie',      'indie');

-- ============================================================
-- USERS
-- password_hash = BCrypt("Vibe@2024", 12)
-- Dùng SeedRunner.java để tái tạo hash nếu cần
-- ============================================================

-- 1 Admin
INSERT INTO users (id, username, email, password_hash, role, display_name, subscription_type, is_active, is_verified)
VALUES (1, 'admin', 'admin@vibe.com',
    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve',
    'admin', 'VIBE Admin', 'premium', TRUE, FALSE);

-- 5 Artists (id 2–6, is_verified=TRUE)
INSERT INTO users (id, username, email, password_hash, role, display_name, artist_bio, monthly_listeners, subscription_type, is_active, is_verified)
VALUES
(2, 'artist_nova',   'nova@vibe.com',
    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve',
    'artist', 'Nova Wave', 'Electronic music producer from Hanoi.', 124500, 'premium', TRUE, TRUE),
(3, 'artist_minh',   'minh@vibe.com',
    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve',
    'artist', 'Minh Tâm', 'V-pop singer-songwriter from HCMC.', 89200, 'premium', TRUE, TRUE),
(4, 'artist_luna',   'luna@vibe.com',
    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve',
    'artist', 'Luna Sky', 'Indie pop artist with dreamy vibes.', 67800, 'free', TRUE, TRUE),
(5, 'artist_rex',    'rex@vibe.com',
    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve',
    'artist', 'Rex Flow', 'Hip-hop artist from Da Nang.', 203100, 'premium', TRUE, TRUE),
(6, 'artist_echo',   'echo@vibe.com',
    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve',
    'artist', 'Echo Beats', 'R&B producer and vocalist.', 55400, 'free', TRUE, TRUE);

-- 20 Regular users (id 7–26)
INSERT INTO users (id, username, email, password_hash, role, display_name, subscription_type, is_active)
VALUES
( 7, 'user_an',      'an@vibe.com',      '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Nguyễn An',    'free',    TRUE),
( 8, 'user_binh',    'binh@vibe.com',    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Trần Bình',   'premium', TRUE),
( 9, 'user_chi',     'chi@vibe.com',     '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Lê Chí',      'free',    TRUE),
(10, 'user_dung',    'dung@vibe.com',    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Phạm Dũng',   'premium', TRUE),
(11, 'user_em',      'em@vibe.com',      '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Võ Em',       'free',    TRUE),
(12, 'user_giang',   'giang@vibe.com',   '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Đỗ Giang',    'free',    TRUE),
(13, 'user_huong',   'huong@vibe.com',   '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Bùi Hương',   'premium', TRUE),
(14, 'user_khanh',   'khanh@vibe.com',   '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Đinh Khánh',  'free',    TRUE),
(15, 'user_lan',     'lan@vibe.com',     '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Hồ Lan',      'premium', TRUE),
(16, 'user_mai',     'mai@vibe.com',     '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Trịnh Mai',   'free',    TRUE),
(17, 'user_nam',     'nam@vibe.com',     '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Cao Nam',     'free',    TRUE),
(18, 'user_oanh',    'oanh@vibe.com',    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Ngô Oanh',    'premium', TRUE),
(19, 'user_phong',   'phong@vibe.com',   '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Lý Phong',    'free',    TRUE),
(20, 'user_quynh',   'quynh@vibe.com',   '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Dương Quỳnh', 'premium', TRUE),
(21, 'user_son',     'son@vibe.com',     '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Hoàng Sơn',   'free',    TRUE),
(22, 'user_thao',    'thao@vibe.com',    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Phan Thảo',   'free',    TRUE),
(23, 'user_uyen',    'uyen@vibe.com',    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Tô Uyên',     'premium', TRUE),
(24, 'user_viet',    'viet@vibe.com',    '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Đặng Việt',   'free',    TRUE),
(25, 'user_xuyen',   'xuyen@vibe.com',   '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Kiều Xuyên',  'free',    TRUE),
(26, 'user_yen',     'yen@vibe.com',     '$2a$12$CdTByGRdPjum.nnB/XyQHekN7skwB3AR7Z6Ese/ZZGiTIxcCo3Bve', 'user', 'Vũ Yến',      'premium', TRUE);

-- ============================================================
-- ALBUMS (10 albums — mỗi artist 2 album)
-- ============================================================
INSERT INTO albums (id, artist_id, title, album_type, release_date, total_tracks)
VALUES
( 1, 2, 'Neon Dreams',      'album',  '2023-03-15', 5),
( 2, 2, 'Digital Pulse',    'ep',     '2024-01-20', 5),
( 3, 3, 'Tâm Tình',         'album',  '2023-06-01', 5),
( 4, 3, 'Mùa Hè Xanh',     'single', '2024-02-14', 5),
( 5, 4, 'Cloud Nine',       'album',  '2023-09-10', 5),
( 6, 4, 'Stargazer',        'ep',     '2024-03-05', 5),
( 7, 5, 'Street Chronicles','album',  '2023-11-20', 5),
( 8, 5, 'Flow State',       'album',  '2024-04-01', 5),
( 9, 6, 'Velvet Nights',    'album',  '2023-07-07', 5),
(10, 6, 'Soul Sessions',    'ep',     '2024-05-12', 5);

-- ============================================================
-- SONGS (50 bài — 5 bài mỗi album)
-- file_url trỏ đến thư mục audio local (cần thêm file thực tế)
-- ============================================================
INSERT INTO songs (id, album_id, artist_id, title, duration_seconds, file_url, track_number, play_count, is_explicit, is_available)
VALUES
-- Album 1: Neon Dreams (artist: Nova Wave id=2)
( 1,  1, 2, 'Neon Dreams Intro',   183, '/audio/sample.wav', 1, 15200, FALSE, TRUE),
( 2,  1, 2, 'Electric City',       217, '/audio/sample.wav', 2, 28400, FALSE, TRUE),
( 3,  1, 2, 'Midnight Rave',       245, '/audio/sample.wav', 3, 19800, FALSE, TRUE),
( 4,  1, 2, 'Synthwave Love',      198, '/audio/sample.wav', 4, 32100, FALSE, TRUE),
( 5,  1, 2, 'Fade to Dawn',        221, '/audio/sample.wav', 5, 11600, FALSE, TRUE),
-- Album 2: Digital Pulse
( 6,  2, 2, 'Digital Pulse',       203, '/audio/sample.wav',   1, 44500, FALSE, TRUE),
( 7,  2, 2, 'Binary Sunset',       234, '/audio/sample.wav',   2, 37200, FALSE, TRUE),
( 8,  2, 2, 'Glitch Hop',          189, '/audio/sample.wav',   3, 22100, FALSE, TRUE),
( 9,  2, 2, 'Algorithm Love',      256, '/audio/sample.wav',   4, 18900, FALSE, TRUE),
(10,  2, 2, 'Data Stream',         211, '/audio/sample.wav',   5,  9800, FALSE, TRUE),
-- Album 3: Tâm Tình (artist: Minh Tâm id=3)
(11,  3, 3, 'Tâm Tình',            247, '/audio/sample.wav',   1, 56700, FALSE, TRUE),
(12,  3, 3, 'Nơi Ấy',             213, '/audio/sample.wav',   2, 43100, FALSE, TRUE),
(13,  3, 3, 'Nhớ Mãi',            228, '/audio/sample.wav',   3, 38900, FALSE, TRUE),
(14,  3, 3, 'Bước Chân',          195, '/audio/sample.wav',   4, 29400, FALSE, TRUE),
(15,  3, 3, 'Về Nhà Thôi',        261, '/audio/sample.wav',   5, 67200, FALSE, TRUE),
-- Album 4: Mùa Hè Xanh
(16,  4, 3, 'Mùa Hè Xanh',        234, '/audio/sample.wav',  1, 82300, FALSE, TRUE),
(17,  4, 3, 'Sóng Biển',          218, '/audio/sample.wav',  2, 54100, FALSE, TRUE),
(18,  4, 3, 'Hoa Vàng',           199, '/audio/sample.wav',  3, 31800, FALSE, TRUE),
(19,  4, 3, 'Trời Trong',         243, '/audio/sample.wav',  4, 27600, FALSE, TRUE),
(20,  4, 3, 'Chiều Hè',           207, '/audio/sample.wav',  5, 19200, FALSE, TRUE),
-- Album 5: Cloud Nine (artist: Luna Sky id=4)
(21,  5, 4, 'Cloud Nine',         252, '/audio/sample.wav',   1, 33800, FALSE, TRUE),
(22,  5, 4, 'Floating',           228, '/audio/sample.wav',   2, 28100, FALSE, TRUE),
(23,  5, 4, 'Pastel Dreams',      214, '/audio/sample.wav',   3, 19400, FALSE, TRUE),
(24,  5, 4, 'Soft Light',         238, '/audio/sample.wav',   4, 24700, FALSE, TRUE),
(25,  5, 4, 'Cotton Sky',         201, '/audio/sample.wav',   5, 15300, FALSE, TRUE),
-- Album 6: Stargazer
(26,  6, 4, 'Stargazer',          267, '/audio/sample.wav',   1, 41200, FALSE, TRUE),
(27,  6, 4, 'Constellation',      232, '/audio/sample.wav',   2, 31500, FALSE, TRUE),
(28,  6, 4, 'Lunar Echo',         218, '/audio/sample.wav',   3, 23800, FALSE, TRUE),
(29,  6, 4, 'Nebula',             244, '/audio/sample.wav',   4, 18100, FALSE, TRUE),
(30,  6, 4, 'Orbit',              209, '/audio/sample.wav',   5, 12400, FALSE, TRUE),
-- Album 7: Street Chronicles (artist: Rex Flow id=5)
(31,  7, 5, 'Street Chronicles',  198, '/audio/sample.wav',   1, 71400, TRUE,  TRUE),
(32,  7, 5, 'Hustle All Day',     213, '/audio/sample.wav',   2, 89200, TRUE,  TRUE),
(33,  7, 5, 'From Nothing',       234, '/audio/sample.wav',   3, 63100, TRUE,  TRUE),
(34,  7, 5, 'City Nights',        221, '/audio/sample.wav',   4, 54800, FALSE, TRUE),
(35,  7, 5, 'Real Talk',          207, '/audio/sample.wav',   5, 47300, TRUE,  TRUE),
-- Album 8: Flow State
(36,  8, 5, 'Flow State',         245, '/audio/sample.wav',   1, 112000, FALSE, TRUE),
(37,  8, 5, 'In the Zone',        219, '/audio/sample.wav',   2, 98400,  TRUE,  TRUE),
(38,  8, 5, 'Locked In',          238, '/audio/sample.wav',   3, 76200,  FALSE, TRUE),
(39,  8, 5, 'Steady',             204, '/audio/sample.wav',   4, 61500,  FALSE, TRUE),
(40,  8, 5, 'No Limits',          256, '/audio/sample.wav',   5, 88900,  TRUE,  TRUE),
-- Album 9: Velvet Nights (artist: Echo Beats id=6)
(41,  9, 6, 'Velvet Nights',      271, '/audio/sample.wav',   1, 29300, FALSE, TRUE),
(42,  9, 6, 'Smooth Operator',    248, '/audio/sample.wav',   2, 34700, FALSE, TRUE),
(43,  9, 6, 'After Midnight',     233, '/audio/sample.wav',   3, 27100, FALSE, TRUE),
(44,  9, 6, 'Soul Fire',          219, '/audio/sample.wav',   4, 21800, FALSE, TRUE),
(45,  9, 6, 'Warm Embrace',       257, '/audio/sample.wav',   5, 18500, FALSE, TRUE),
-- Album 10: Soul Sessions
(46, 10, 6, 'Soul Sessions',      242, '/audio/sample.wav',   1, 38400, FALSE, TRUE),
(47, 10, 6, 'Deep Feeling',       228, '/audio/sample.wav',   2, 31200, FALSE, TRUE),
(48, 10, 6, 'Heartbeat',          215, '/audio/sample.wav',   3, 26900, FALSE, TRUE),
(49, 10, 6, 'Soulmate',           251, '/audio/sample.wav',   4, 22300, FALSE, TRUE),
(50, 10, 6, 'Final Note',         239, '/audio/sample.wav',   5, 17600, FALSE, TRUE);

-- ============================================================
-- SONG_GENRES (gán thể loại cho bài hát)
-- ============================================================
INSERT INTO song_genres (song_id, genre_id) VALUES
-- Electronic songs (album 1,2)
(1,4),(2,4),(3,4),(4,4),(5,4),
(6,4),(7,4),(8,4),(9,4),(10,4),
-- Pop/R&B songs (album 3,4)
(11,1),(11,3),(12,1),(13,1),(14,3),(15,1),
(16,1),(17,1),(18,1),(19,3),(20,1),
-- Indie songs (album 5,6)
(21,5),(22,5),(23,5),(24,5),(25,5),
(26,5),(27,5),(28,5),(29,4),(30,5),
-- Hip-hop songs (album 7,8)
(31,2),(32,2),(33,2),(34,2),(35,2),
(36,2),(37,2),(38,2),(39,2),(40,2),
-- R&B songs (album 9,10)
(41,3),(42,3),(43,3),(44,3),(45,3),
(46,3),(47,3),(48,3),(49,3),(50,3);

-- ============================================================
-- PLAYLISTS (10 playlist — tạo bởi users khác nhau)
-- ============================================================
INSERT INTO playlists (id, user_id, title, description, is_public, total_songs)
VALUES
( 1,  7, 'Chill Vibes',        'Perfect for lazy afternoons',    TRUE,  5),
( 2,  8, 'Workout Mix',        'High energy workout playlist',   TRUE,  5),
( 3,  9, 'Late Night Feels',   'For those sleepless nights',     TRUE,  5),
( 4, 10, 'V-Pop Hits',         'Best Vietnamese pop songs',      TRUE,  5),
( 5, 11, 'Electronic Rave',    'Dance floor bangers',            TRUE,  5),
( 6, 12, 'Hip-Hop Favourites', 'The best rap tracks',            TRUE,  5),
( 7, 13, 'Soul & R&B',         'Smooth R&B grooves',             TRUE,  5),
( 8, 14, 'Indie Afternoons',   'Indie gems for relaxing',        TRUE,  5),
( 9, 15, 'My Private Mix',     'Personal playlist',              FALSE, 5),
(10, 16, 'Top 50',             'Most played tracks',             TRUE,  5);

-- ============================================================
-- PLAYLIST_SONGS (5 bài mỗi playlist)
-- ============================================================
INSERT INTO playlist_songs (playlist_id, song_id, position, added_by) VALUES
-- Playlist 1: Chill Vibes
(1, 22, 1, 7),(1, 23, 2, 7),(1, 41, 3, 7),(1, 42, 4, 7),(1, 47, 5, 7),
-- Playlist 2: Workout Mix
(2, 32, 1, 8),(2, 36, 2, 8),(2, 37, 3, 8),(2, 40, 4, 8),(2, 33, 5, 8),
-- Playlist 3: Late Night Feels
(3, 43, 1, 9),(3, 44, 2, 9),(3, 45, 3, 9),(3, 49, 4, 9),(3, 5,  5, 9),
-- Playlist 4: V-Pop Hits
(4, 11, 1,10),(4, 15, 2,10),(4, 16, 3,10),(4, 17, 4,10),(4, 12, 5,10),
-- Playlist 5: Electronic Rave
(5,  6, 1,11),(5,  7, 2,11),(5,  2, 3,11),(5,  3, 4,11),(5,  8, 5,11),
-- Playlist 6: Hip-Hop Favourites
(6, 31, 1,12),(6, 35, 2,12),(6, 38, 3,12),(6, 39, 4,12),(6, 34, 5,12),
-- Playlist 7: Soul & R&B
(7, 46, 1,13),(7, 48, 2,13),(7, 50, 3,13),(7, 41, 4,13),(7, 42, 5,13),
-- Playlist 8: Indie Afternoons
(8, 21, 1,14),(8, 24, 2,14),(8, 26, 3,14),(8, 27, 4,14),(8, 30, 5,14),
-- Playlist 9: Private Mix
(9, 15, 1,15),(9, 36, 2,15),(9, 11, 3,15),(9, 32, 4,15),(9, 46, 5,15),
-- Playlist 10: Top 50
(10,36, 1,16),(10,32,2,16),(10,15,3,16),(10,16,4,16),(10,11,5,16);

-- ============================================================
-- LIKED_SONGS (sample)
-- ============================================================
INSERT INTO liked_songs (user_id, song_id) VALUES
(7,1),(7,6),(7,11),(7,36),(7,41),
(8,2),(8,7),(8,32),(8,37),(8,46),
(9,3),(9,15),(9,31),(9,41),(9,50),
(10,11),(10,16),(10,36),(10,46),(10,26);

-- ============================================================
-- USER_ARTIST_FOLLOWS (mỗi user follow 1-2 artist)
-- ============================================================
INSERT INTO user_artist_follows (user_id, artist_id) VALUES
(7,2),(7,5),(8,3),(8,4),(9,5),(9,6),
(10,3),(10,2),(11,4),(12,5),(13,6),(14,4),
(15,2),(16,3),(17,5),(18,6),(19,2),(20,4);

-- ============================================================
-- PLAY_HISTORY (sample history)
-- ============================================================
INSERT INTO play_history (user_id, song_id, played_at, seconds_played, device_type) VALUES
(7,  1,  '2024-05-01 08:00:00', 183, 'desktop'),
(7,  6,  '2024-05-01 08:03:30', 203, 'desktop'),
(8,  32, '2024-05-01 09:15:00', 198, 'mobile'),
(9,  11, '2024-05-01 10:30:00', 247, 'desktop'),
(10, 16, '2024-05-01 12:00:00', 234, 'web'),
(11, 36, '2024-05-01 14:00:00', 245, 'desktop'),
(12, 41, '2024-05-01 15:30:00', 271, 'mobile'),
(13, 46, '2024-05-01 17:00:00', 242, 'desktop'),
(14, 21, '2024-05-01 19:00:00', 252, 'tv'),
(15, 26, '2024-05-01 20:30:00', 267, 'desktop');
