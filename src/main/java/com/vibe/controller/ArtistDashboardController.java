package com.vibe.controller;

import com.vibe.dao.AlbumDAO;
import com.vibe.dao.DashboardDAO;
import com.vibe.dao.SongDAO;
import com.vibe.model.Album;
import com.vibe.model.DashboardStats;
import com.vibe.model.Song;
import com.vibe.model.User;
import com.vibe.model.enums.AlbumType;
import com.vibe.service.AuthService;
import com.vibe.util.SessionManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

public class ArtistDashboardController {
    private static final Logger log = LoggerFactory.getLogger(ArtistDashboardController.class);

    @FXML private Label titleLabel;
    @FXML private Label statusLabel;
    @FXML private Label songsLabel;
    @FXML private Label albumsLabel;
    @FXML private Label playsLabel;
    @FXML private Label revenueLabel;
    @FXML private TableView<Song> songsTable;
    @FXML private TextField songTitleField;
    @FXML private TextField durationField;
    @FXML private TextField fileUrlField;
    @FXML private TextField coverUrlField;
    @FXML private TextField albumTitleField;

    private final SongDAO songDAO = new SongDAO();
    private final AlbumDAO albumDAO = new AlbumDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @FXML
    public void initialize() {
        setupSongsTable();
        User user = currentUser();
        titleLabel.setText("Artist Dashboard · " + displayName(user));
        statusLabel.setText(user.isVerified() ? "Approved artist" : "Pending admin approval");
        statusLabel.getStyleClass().add(user.isVerified() ? "status-approved" : "status-pending");
        refresh();
    }

    @SuppressWarnings("unchecked")
    private void setupSongsTable() {
        TableColumn<Song, String> title = new TableColumn<>("Title");
        title.setCellValueFactory(new PropertyValueFactory<>("title"));
        title.setPrefWidth(220);

        TableColumn<Song, String> album = new TableColumn<>("Album");
        album.setCellValueFactory(new PropertyValueFactory<>("albumTitle"));
        album.setPrefWidth(180);

        TableColumn<Song, String> duration = new TableColumn<>("Duration");
        duration.setCellValueFactory(new PropertyValueFactory<>("formattedDuration"));
        duration.setPrefWidth(90);

        TableColumn<Song, Long> plays = new TableColumn<>("Plays");
        plays.setCellValueFactory(new PropertyValueFactory<>("playCount"));
        plays.setPrefWidth(90);

        songsTable.getColumns().setAll(title, album, duration, plays);
    }

    @FXML
    private void refresh() {
        User user = currentUser();
        new Thread(() -> {
            DashboardStats stats = dashboardDAO.findArtistStats(user.getId());
            List<Song> songs = songDAO.findByArtistId(user.getId());
            Platform.runLater(() -> {
                songsLabel.setText(String.valueOf(stats.getSongCount()));
                albumsLabel.setText(String.valueOf(stats.getAlbumCount()));
                playsLabel.setText(String.valueOf(stats.getTotalPlays()));
                revenueLabel.setText(String.format("$%.2f", stats.getRevenue()));
                songsTable.setItems(FXCollections.observableArrayList(songs));
            });
        }).start();
    }

    @FXML
    private void uploadSong() {
        User user = currentUser();
        if (!user.isVerified()) {
            showInfo("Tài khoản artist cần admin duyệt trước khi đăng bài.");
            return;
        }

        String title = songTitleField.getText().trim();
        String fileUrl = fileUrlField.getText().trim();
        int duration = parseDuration(durationField.getText().trim());
        if (title.isEmpty() || fileUrl.isEmpty() || duration <= 0) {
            showInfo("Nhập title, duration > 0 và audio URL/resource path.");
            return;
        }

        new Thread(() -> {
            Integer albumId = ensureAlbum(user, albumTitleField.getText().trim());
            Song song = new Song();
            song.setArtistId(user.getId());
            song.setAlbumId(albumId);
            song.setTitle(title);
            song.setDurationSeconds(duration);
            song.setFileUrl(fileUrl);
            song.setCoverUrl(coverUrlField.getText().trim().isEmpty() ? null : coverUrlField.getText().trim());
            song.setTrackNumber(null);
            song.setExplicit(false);
            song.setAvailable(true);
            int id = songDAO.save(song);
            Platform.runLater(() -> {
                if (id > 0) {
                    clearForm();
                    refresh();
                    showInfo("Đã đăng bài: " + title);
                } else {
                    showInfo("Không đăng được bài. Kiểm tra dữ liệu và database.");
                }
            });
        }).start();
    }

    @FXML
    private void deleteSelectedSong() {
        Song song = songsTable.getSelectionModel().getSelectedItem();
        if (song == null) {
            showInfo("Chọn một bài hát trước.");
            return;
        }
        new Thread(() -> {
            boolean ok = songDAO.softDelete(song.getId());
            Platform.runLater(() -> {
                refresh();
                showInfo(ok ? "Đã xóa mềm bài hát." : "Không xóa được bài hát.");
            });
        }).start();
    }

    @FXML
    private void openUserApp() {
        navigate("/fxml/main.fxml", "VIBE");
    }

    @FXML
    private void logout() {
        new AuthService().logout();
        navigate("/fxml/login.fxml", "VIBE");
    }

    private Integer ensureAlbum(User user, String title) {
        if (title.isEmpty()) return null;
        Album album = new Album();
        album.setArtistId(user.getId());
        album.setTitle(title);
        album.setAlbumType(AlbumType.single);
        album.setReleaseDate(LocalDate.now());
        album.setTotalTracks(1);
        int id = albumDAO.save(album);
        return id > 0 ? id : null;
    }

    private int parseDuration(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void clearForm() {
        songTitleField.clear();
        durationField.clear();
        fileUrlField.clear();
        coverUrlField.clear();
        albumTitleField.clear();
    }

    private User currentUser() {
        return SessionManager.getInstance().getCurrentUser();
    }

    private String displayName(User user) {
        return user.getDisplayName() != null ? user.getDisplayName() : user.getUsername();
    }

    private void navigate(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Scene scene = new Scene(loader.load(), 1280, 720);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(title);
        } catch (Exception e) {
            log.error("Cannot navigate to {}", fxml, e);
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("VIBE Artist");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(titleLabel.getScene().getWindow());
        alert.showAndWait();
    }
}
