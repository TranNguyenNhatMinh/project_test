package com.vibe.controller;

import com.vibe.dao.DashboardDAO;
import com.vibe.dao.SongDAO;
import com.vibe.dao.UserDAO;
import com.vibe.model.DashboardStats;
import com.vibe.model.Song;
import com.vibe.model.User;
import com.vibe.model.enums.UserRole;
import com.vibe.service.AuthService;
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

import java.util.List;

public class AdminDashboardController {
    private static final Logger log = LoggerFactory.getLogger(AdminDashboardController.class);

    @FXML private Label usersLabel;
    @FXML private Label artistsLabel;
    @FXML private Label songsLabel;
    @FXML private Label playsLabel;
    @FXML private Label revenueLabel;
    @FXML private TableView<User> usersTable;
    @FXML private TableView<Song> songsTable;

    private final UserDAO userDAO = new UserDAO();
    private final SongDAO songDAO = new SongDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @FXML
    public void initialize() {
        setupUsersTable();
        setupSongsTable();
        refresh();
    }

    @SuppressWarnings("unchecked")
    private void setupUsersTable() {
        TableColumn<User, String> username = new TableColumn<>("Username");
        username.setCellValueFactory(new PropertyValueFactory<>("username"));
        username.setPrefWidth(130);

        TableColumn<User, String> email = new TableColumn<>("Email");
        email.setCellValueFactory(new PropertyValueFactory<>("email"));
        email.setPrefWidth(220);

        TableColumn<User, UserRole> role = new TableColumn<>("Role");
        role.setCellValueFactory(new PropertyValueFactory<>("role"));
        role.setPrefWidth(90);

        TableColumn<User, Boolean> active = new TableColumn<>("Active");
        active.setCellValueFactory(new PropertyValueFactory<>("active"));
        active.setPrefWidth(80);

        TableColumn<User, Boolean> verified = new TableColumn<>("Verified");
        verified.setCellValueFactory(new PropertyValueFactory<>("verified"));
        verified.setPrefWidth(90);

        usersTable.getColumns().setAll(username, email, role, active, verified);
    }

    @SuppressWarnings("unchecked")
    private void setupSongsTable() {
        TableColumn<Song, String> title = new TableColumn<>("Title");
        title.setCellValueFactory(new PropertyValueFactory<>("title"));
        title.setPrefWidth(220);

        TableColumn<Song, String> artist = new TableColumn<>("Artist");
        artist.setCellValueFactory(new PropertyValueFactory<>("artistName"));
        artist.setPrefWidth(160);

        TableColumn<Song, Long> plays = new TableColumn<>("Plays");
        plays.setCellValueFactory(new PropertyValueFactory<>("playCount"));
        plays.setPrefWidth(90);

        TableColumn<Song, Boolean> available = new TableColumn<>("Available");
        available.setCellValueFactory(new PropertyValueFactory<>("available"));
        available.setPrefWidth(100);

        songsTable.getColumns().setAll(title, artist, plays, available);
    }

    @FXML
    private void refresh() {
        new Thread(() -> {
            DashboardStats stats = dashboardDAO.findAdminStats();
            List<User> users = userDAO.findAll();
            List<Song> songs = songDAO.findAll(200);
            Platform.runLater(() -> {
                usersLabel.setText(String.valueOf(stats.getUserCount()));
                artistsLabel.setText(String.valueOf(stats.getArtistCount()));
                songsLabel.setText(String.valueOf(stats.getSongCount()));
                playsLabel.setText(String.valueOf(stats.getTotalPlays()));
                revenueLabel.setText(String.format("$%.2f", stats.getRevenue()));
                usersTable.setItems(FXCollections.observableArrayList(users));
                songsTable.setItems(FXCollections.observableArrayList(songs));
            });
        }).start();
    }

    @FXML
    private void approveArtist() {
        User user = selectedUser();
        if (user == null || !user.isArtist()) {
            showInfo("Chọn một artist để duyệt.");
            return;
        }
        updateUser(() -> userDAO.setArtistVerified(user.getId(), true), "Đã duyệt artist.");
    }

    @FXML
    private void toggleUserActive() {
        User user = selectedUser();
        if (user == null) {
            showInfo("Chọn một user trước.");
            return;
        }
        updateUser(() -> userDAO.setActive(user.getId(), !user.isActive()),
                user.isActive() ? "Đã khóa user." : "Đã kích hoạt user.");
    }

    @FXML
    private void hideSong() {
        Song song = songsTable.getSelectionModel().getSelectedItem();
        if (song == null) {
            showInfo("Chọn một bài hát trước.");
            return;
        }
        new Thread(() -> {
            boolean ok = songDAO.setAvailable(song.getId(), false);
            Platform.runLater(() -> {
                refresh();
                showInfo(ok ? "Đã ẩn bài hát." : "Không ẩn được bài hát.");
            });
        }).start();
    }

    @FXML
    private void deleteSong() {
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

    private User selectedUser() {
        return usersTable.getSelectionModel().getSelectedItem();
    }

    private void updateUser(Action action, String success) {
        new Thread(() -> {
            boolean ok = action.run();
            Platform.runLater(() -> {
                refresh();
                showInfo(ok ? success : "Không cập nhật được user.");
            });
        }).start();
    }

    private void navigate(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Scene scene = new Scene(loader.load(), 1280, 720);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            Stage stage = (Stage) usersTable.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(title);
        } catch (Exception e) {
            log.error("Cannot navigate to {}", fxml, e);
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("VIBE Admin");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(usersTable.getScene().getWindow());
        alert.showAndWait();
    }

    @FunctionalInterface
    private interface Action {
        boolean run();
    }
}
