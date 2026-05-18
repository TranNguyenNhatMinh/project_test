# VIBE — Spotify Clone (JavaFX 21 + MySQL)

Dark theme desktop music app built with Java 21, JavaFX 21, MySQL 8.0, and HikariCP.

## Prerequisites

| Tool | Version |
|------|---------|
| Java (JDK) | 21+ |
| Maven | 3.9+ |
| MySQL | 8.0+ |

## Setup

### 1. Database

```sql
-- Tạo DB và chạy schema
mysql -u root -p < src/main/resources/sql/schema.sql

-- Seed dữ liệu mẫu:
mysql -u root -p doan2 < src/main/resources/sql/seed.sql
```

> **Lưu ý seed.sql:** mật khẩu mặc định của tất cả tài khoản seed là `Vibe@2024`.

### 2. Configure database connection

Sửa file `src/main/resources/application.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/doan2?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=YOUR_PASSWORD
db.pool.size=10
```

### 3. Run

```bash
./mvnw clean javafx:run
```

### 4. Regenerate seed passwords (optional)

Nếu muốn reset mật khẩu seed data đúng BCrypt:

```java
// Chạy class này một lần để in ra hash
public class SeedRunner {
    public static void main(String[] args) {
        System.out.println(com.vibe.util.PasswordUtil.hash("Vibe@2024"));
    }
}
```

Thay thế tất cả hash trong `seed.sql` bằng output.

## Project Structure

```
src/main/java/com/vibe/
├── Main.java                          # Application entry point
├── config/
│   └── DatabaseConfig.java            # HikariCP pool
├── model/
│   ├── User.java
│   ├── Song.java
│   ├── Album.java
│   ├── Playlist.java
│   ├── Genre.java
│   ├── PlayHistory.java
│   └── enums/
│       ├── UserRole.java
│       ├── ArtistStatus.java
│       ├── SubscriptionType.java
│       ├── AlbumType.java
│       ├── SongArtistRole.java
│       └── DeviceType.java
├── dao/
│   ├── UserDAO.java
│   ├── SongDAO.java
│   ├── AlbumDAO.java
│   ├── PlaylistDAO.java
│   └── GenreDAO.java
├── service/
│   ├── AuthService.java
│   ├── MusicPlayerService.java
│   └── SearchService.java
├── controller/
│   └── LoginController.java
└── util/
    ├── SessionManager.java
    ├── PasswordUtil.java
    └── ImageLoader.java

src/main/resources/
├── application.properties
├── logback.xml
├── css/styles.css
├── fxml/login.fxml
├── images/                            # Thêm default_cover.png, default_avatar.png
└── sql/
    ├── schema.sql
    └── seed.sql
```

## Default Accounts (after seed)

| Role | Username | Email | Password |
|------|----------|-------|----------|
| Admin | `admin` | admin@vibe.com | `Vibe@2024` |
| Artist | `artist_nova` | nova@vibe.com | `Vibe@2024` |
| User | `user_an` | an@vibe.com | `Vibe@2024` |

Bạn có thể đăng nhập bằng email hoặc username. Ví dụ: `admin` hoặc `admin@vibe.com`.

## Current Features

- Role routing sau login:
  - `user` vào màn nghe nhạc chính.
  - `artist` vào Artist Dashboard.
  - `admin` vào Admin Dashboard.
- USER: đăng ký, đăng nhập, nghe nhạc, tìm kiếm, like/unlike, tạo/xóa playlist, thêm bài vào playlist đầu tiên, follow artist và xem Library.
- ARTIST: có dashboard riêng, đăng bài hát mới, tạo album single khi upload, xem bài đã đăng, xóa mềm bài của mình, xem lượt nghe và doanh thu giả lập.
- ADMIN: có dashboard riêng, xem thống kê toàn hệ thống, duyệt artist, khóa/mở user, ẩn bài hát và xóa mềm bài hát.
- Database ưu tiên soft delete bằng `deleted_at`; schema có thêm bảng `reports` cho luồng moderation.

## Tech Stack

- **Java 21** + **JavaFX 21** (FXML + CSS)
- **MySQL 8.0** + **mysql-connector-j 8.3**
- **HikariCP 5.1** — connection pool
- **jBCrypt 0.4** — password hashing
- **SLF4J 2.0 + Logback 1.5** — logging
- **JavaFX MediaPlayer** — audio playback

## Audio Files

Seed data dùng sẵn `src/main/resources/audio/sample.wav` để app phát được ngay sau khi setup.  
Khi có file nhạc thật, cập nhật cột `songs.file_url` trong DB sang đường dẫn resource tương ứng, ví dụ `/audio/neon_01.mp3`.
