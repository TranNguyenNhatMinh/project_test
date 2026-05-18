package com.vibe.controller;

import com.vibe.dao.AlbumDAO;
import com.vibe.dao.PlaylistDAO;
import com.vibe.dao.SongDAO;
import com.vibe.dao.UserDAO;
import com.vibe.model.Album;
import com.vibe.model.Playlist;
import com.vibe.model.Song;
import com.vibe.model.enums.UserRole;
import com.vibe.service.MusicPlayerService;
import com.vibe.service.SearchService;
import com.vibe.util.SessionManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.time.LocalTime;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    private static final Logger log = LoggerFactory.getLogger(MainController.class);

    // ── Sidebar
    @FXML private Label    userDisplayName;
    @FXML private Label    userRoleLabel;
    @FXML private Label    premiumBadge;
    @FXML private ListView<Playlist> playlistSidebar;
    @FXML private Label    dashboardSectionLabel;
    @FXML private Button   dashboardButton;

    // ── Content
    @FXML private Label    greetingLabel;
    @FXML private HBox     albumsRow;
    @FXML private VBox     latestAlbumsList;
    @FXML private VBox     latestSinglesList;
    @FXML private TextField searchField;

    // ── Player bar
    @FXML private Label    nowPlayingTitle;
    @FXML private Label    nowPlayingArtist;
    @FXML private StackPane nowPlayingCover;
    @FXML private Button   btnPlayPause;
    @FXML private Button   btnLike;
    @FXML private Slider   progressSlider;
    @FXML private Slider   volumeSlider;
    @FXML private Label    currentTimeLabel;
    @FXML private Label    totalTimeLabel;

    private final SongDAO     songDAO     = new SongDAO();
    private final AlbumDAO    albumDAO    = new AlbumDAO();
    private final PlaylistDAO playlistDAO = new PlaylistDAO();
    private final UserDAO     userDAO     = new UserDAO();
    private final SearchService searchService = new SearchService();
    private final MusicPlayerService player = MusicPlayerService.getInstance();

    private List<Song> currentQueue;
    private Song selectedSong;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupUserInfo();
        setupPlayerBindings();
        loadData();
    }

    // ── Setup ─────────────────────────────────────────────────

    private void setupUserInfo() {
        var user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        userDisplayName.setText(user.getDisplayName() != null ? user.getDisplayName() : user.getUsername());
        userRoleLabel.setText(user.getRole().name().toUpperCase() + " · " + user.getSubscriptionType().name().toUpperCase());

        if (premiumBadge != null && user.isPremium()) {
            premiumBadge.setVisible(true);
            premiumBadge.setManaged(true);
        }

        boolean hasDashboard = UserRole.artist.equals(user.getRole()) || UserRole.admin.equals(user.getRole());
        if (dashboardSectionLabel != null && dashboardButton != null) {
            dashboardSectionLabel.setVisible(hasDashboard);
            dashboardSectionLabel.setManaged(hasDashboard);
            dashboardButton.setVisible(hasDashboard);
            dashboardButton.setManaged(hasDashboard);
            dashboardButton.setText(UserRole.admin.equals(user.getRole()) ? "Admin Panel" : "Artist Studio");
        }

        greetingLabel.setText("WHAT'S NEW?");
    }

    private void setupPlayerBindings() {
        // Bind labels
        currentTimeLabel.textProperty().bind(player.currentTimeLabelProperty());
        totalTimeLabel.textProperty().bind(player.totalTimeLabelProperty());

        // Bind progress slider (tránh vòng lặp)
        player.progressProperty().addListener((obs, o, n) -> {
            if (!progressSlider.isValueChanging()) {
                progressSlider.setValue(n.doubleValue());
            }
        });
        progressSlider.setOnMouseReleased(e -> player.seek(progressSlider.getValue()));

        // Volume slider
        volumeSlider.setValue(0.8);
        volumeSlider.valueProperty().addListener((obs, o, n) -> player.setVolume(n.doubleValue()));

        // Play/Pause button icon
        player.playingProperty().addListener((obs, o, playing) ->
            Platform.runLater(() -> btnPlayPause.setText(playing ? "⏸" : "▶"))
        );

        // Now playing info
        player.currentSongProperty().addListener((obs, o, song) -> {
            if (song != null) {
                Platform.runLater(() -> {
                    nowPlayingTitle.setText(song.getTitle());
                    nowPlayingArtist.setText(song.getArtistName() != null ? song.getArtistName() : "");
                    selectedSong = song;
                    refreshCurrentLikeState(song);
                    if (nowPlayingCover != null) {
                        setCoverClass(nowPlayingCover, Math.abs(song.getId()));
                    }
                });
            }
        });
    }

    // ── Data loading ──────────────────────────────────────────

    private void loadData() {
        new Thread(() -> {
            List<Song>     songs     = songDAO.findTopSongs(20);
            List<Album>    albums    = albumDAO.findRecent(10);
            List<Playlist> playlists = playlistDAO.findByUserId(
                SessionManager.getInstance().getCurrentUser().getId()
            );
            currentQueue = songs;

            Platform.runLater(() -> {
                playlistSidebar.setItems(FXCollections.observableArrayList(playlists));
                buildAlbumCards(albums);
                buildTrackList(latestAlbumsList, songs, 0);
                buildTrackList(latestSinglesList, songs.size() > 3 ? songs.subList(3, songs.size()) : songs, 3);
                greetingLabel.setText("WHAT'S NEW?");
            });
        }).start();
    }

    private void buildAlbumCards(List<Album> albums) {
        albumsRow.getChildren().clear();
        int index = 0;
        for (Album album : albums) {
            if (index >= 5) break;

            VBox card = new VBox(7);
            card.getStyleClass().add("album-card");
            card.setPrefWidth(120);

            StackPane cover = new StackPane();
            cover.getStyleClass().addAll("album-cover", "cover-" + (index % 6));

            Label mark = new Label(index == 0 ? "▲" : index == 1 ? "▯" : index == 2 ? "✦" : index == 3 ? "◉" : "◇");
            mark.setStyle("-fx-text-fill: rgba(255,255,255,0.76); -fx-font-size: 42px; -fx-font-weight: bold;");
            cover.getChildren().add(mark);

            Label title = new Label(album.getTitle());
            title.getStyleClass().add("album-name");
            title.setMaxWidth(120);

            Label artist = new Label(album.getArtistName() != null ? album.getArtistName() : "");
            artist.getStyleClass().add("album-artist");
            artist.setMaxWidth(120);

            card.getChildren().addAll(cover, title, artist);
            card.setOnMouseClicked(e -> loadAlbumSongs(album));

            albumsRow.getChildren().add(card);
            index++;
        }
    }

    private void buildTrackList(VBox container, List<Song> songs, int offset) {
        container.getChildren().clear();
        int limit = Math.min(3, songs.size());
        for (int i = 0; i < limit; i++) {
            Song song = songs.get(i);
            HBox row = new HBox(12);
            row.getStyleClass().add("track-row");
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            Label index = new Label(String.format("%02d", i + 1));
            index.getStyleClass().add("track-index");
            index.setMinWidth(22);

            StackPane thumb = new StackPane();
            thumb.getStyleClass().addAll("song-thumb", "cover-" + ((i + offset) % 6));

            VBox copy = new VBox(1);
            Label title = new Label(song.getTitle());
            title.getStyleClass().add("song-title");
            Label artist = new Label(song.getArtistName() != null ? song.getArtistName() : "");
            artist.getStyleClass().add("song-artist");
            copy.getChildren().addAll(title, artist);

            Region spacer = new Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

            Button like = new Button("♡");
            like.getStyleClass().add("track-action");
            like.setOnAction(e -> {
                toggleLike(song);
                e.consume();
            });
            Button add = new Button("+");
            add.getStyleClass().add("track-action");
            add.setOnAction(e -> {
                addToFirstPlaylist(song);
                e.consume();
            });
            Button more = new Button("...");
            more.getStyleClass().add("track-action");
            more.setText("Follow");
            more.setOnAction(e -> {
                followArtist(song);
                e.consume();
            });

            row.getChildren().addAll(index, thumb, copy, spacer, like, add, more);
            row.setOnMouseClicked(e -> playSong(song));
            container.getChildren().add(row);
        }
    }

    private void setCoverClass(StackPane cover, int seed) {
        cover.getStyleClass().removeIf(style -> style.startsWith("cover-"));
        cover.getStyleClass().add("cover-" + (seed % 6));
    }

    private void loadAlbumSongs(Album album) {
        new Thread(() -> {
            List<Song> songs = songDAO.findByAlbumId(album.getId());
            currentQueue = songs;
            Platform.runLater(() -> {
                buildTrackList(latestAlbumsList, songs, 0);
                buildTrackList(latestSinglesList, songs.size() > 3 ? songs.subList(3, songs.size()) : songs, 3);
                greetingLabel.setText("WHAT'S NEW?");
            });
        }).start();
    }

    // ── Player controls ───────────────────────────────────────

    @FXML private void handlePlayPause() { player.togglePlayPause(); }
    @FXML private void handleNext()      { player.next(); }
    @FXML private void handlePrev()      { player.previous(); }
    @FXML private void handleShuffle()   { player.toggleShuffle(); }
    @FXML private void handleRepeat()    { player.toggleRepeat(); }

    private void playSong(Song song) {
        selectedSong = song;
        if (currentQueue != null) {
            int idx = currentQueue.indexOf(song);
            player.setQueue(currentQueue, idx >= 0 ? idx : 0);
        } else {
            player.play(song);
        }
    }

    @FXML private void playFirstSong() {
        if (currentQueue != null && !currentQueue.isEmpty()) {
            playSong(currentQueue.get(0));
        }
    }

    @FXML private void handleLikeCurrent() {
        Song song = player.getCurrentSong() != null ? player.getCurrentSong() : selectedSong;
        if (song == null) {
            showInfo("Chưa chọn bài hát nào.");
            return;
        }
        toggleLike(song);
    }

    private void toggleLike(Song song) {
        var user = SessionManager.getInstance().getCurrentUser();
        if (user == null || song == null) return;

        new Thread(() -> {
            boolean ok = songDAO.toggleLike(user.getId(), song.getId());
            boolean liked = ok && songDAO.isLiked(user.getId(), song.getId());
            Platform.runLater(() -> {
                if (song.equals(player.getCurrentSong()) || song.equals(selectedSong)) {
                    btnLike.setText(liked ? "♥" : "♡");
                }
            });
        }).start();
    }

    private void refreshCurrentLikeState(Song song) {
        var user = SessionManager.getInstance().getCurrentUser();
        if (user == null || song == null) {
            btnLike.setText("♡");
            return;
        }
        new Thread(() -> {
            boolean liked = songDAO.isLiked(user.getId(), song.getId());
            Platform.runLater(() -> btnLike.setText(liked ? "♥" : "♡"));
        }).start();
    }

    private void followArtist(Song song) {
        var user = SessionManager.getInstance().getCurrentUser();
        if (user == null || song == null) return;

        new Thread(() -> {
            boolean ok = userDAO.followArtist(user.getId(), song.getArtistId());
            Platform.runLater(() -> showInfo(ok ? "Đã follow artist." : "Không follow được artist."));
        }).start();
    }

    private void addToFirstPlaylist(Song song) {
        var user = SessionManager.getInstance().getCurrentUser();
        if (user == null || song == null) return;

        new Thread(() -> {
            List<Playlist> playlists = playlistDAO.findByUserId(user.getId());
            if (playlists.isEmpty()) {
                Platform.runLater(() -> showInfo("Tạo playlist trước khi thêm bài."));
                return;
            }
            boolean ok = playlistDAO.addSong(playlists.get(0).getId(), song.getId(), user.getId());
            Platform.runLater(() -> showInfo(ok
                ? "Đã thêm vào playlist: " + playlists.get(0).getTitle()
                : "Bài hát có thể đã nằm trong playlist."));
        }).start();
    }

    // ── Search ────────────────────────────────────────────────

    @FXML private void handleSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) return;
        new Thread(() -> {
            List<Song> results = searchService.searchSongs(kw);
            currentQueue = results;
            Platform.runLater(() -> {
                buildTrackList(latestAlbumsList, results, 0);
                buildTrackList(latestSinglesList, results.size() > 3 ? results.subList(3, results.size()) : results, 3);
                greetingLabel.setText("RESULTS");
            });
        }).start();
    }

    // ── Sidebar nav ───────────────────────────────────────────

    @FXML private void showHome()    { loadData(); }
    @FXML private void showSearch()  { searchField.requestFocus(); }
    @FXML private void showLibrary() {
        new Thread(() -> {
            int uid = SessionManager.getInstance().getCurrentUser().getId();
            List<Playlist> playlists = playlistDAO.findByUserId(uid);
            int followedArtists = userDAO.findFollowedArtists(uid).size();
            List<Song> songs = playlists.isEmpty()
                ? List.of()
                : songDAO.findByPlaylistId(playlists.get(0).getId());
            currentQueue = songs;

            Platform.runLater(() -> {
                playlistSidebar.setItems(FXCollections.observableArrayList(playlists));
                buildTrackList(latestAlbumsList, songs, 0);
                buildTrackList(latestSinglesList, songs.size() > 3 ? songs.subList(3, songs.size()) : songs, 3);
                greetingLabel.setText((playlists.isEmpty() ? "PLAYLISTS" : playlists.get(0).getTitle().toUpperCase())
                    + " · FOLLOWED ARTISTS " + followedArtists);
                if (playlists.isEmpty()) showInfo("Bạn chưa có playlist nào.");
            });
        }).start();
    }
    @FXML private void showLiked() {
        new Thread(() -> {
            int uid = SessionManager.getInstance().getCurrentUser().getId();
            List<Song> liked = songDAO.findLikedSongs(uid);
            currentQueue = liked;
            Platform.runLater(() -> {
                buildTrackList(latestAlbumsList, liked, 0);
                buildTrackList(latestSinglesList, liked.size() > 3 ? liked.subList(3, liked.size()) : liked, 3);
                greetingLabel.setText("FAVOURITES");
            });
        }).start();
    }
    @FXML private void createPlaylist() {
        TextInputDialog dialog = new TextInputDialog("My Playlist");
        dialog.setTitle("New Playlist");
        dialog.setHeaderText("Tạo playlist mới");
        dialog.setContentText("Tên playlist:");
        dialog.initOwner(currentWindow());

        dialog.showAndWait()
            .map(String::trim)
            .filter(name -> !name.isEmpty())
            .ifPresent(name -> new Thread(() -> {
                var user = SessionManager.getInstance().getCurrentUser();
                Playlist playlist = new Playlist();
                playlist.setUserId(user.getId());
                playlist.setTitle(name);
                playlist.setDescription("");
                playlist.setPublic(true);
                int id = playlistDAO.save(playlist);
                Platform.runLater(() -> {
                    if (id > 0) {
                        showLibrary();
                        showInfo("Đã tạo playlist: " + name);
                    } else {
                        showInfo("Không tạo được playlist. Vui lòng thử lại.");
                    }
                });
            }).start());
    }

    @FXML private void deleteFirstPlaylist() {
        var user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        new Thread(() -> {
            List<Playlist> playlists = playlistDAO.findByUserId(user.getId());
            if (playlists.isEmpty()) {
                Platform.runLater(() -> showInfo("Bạn chưa có playlist nào."));
                return;
            }
            Playlist playlist = playlists.get(0);
            boolean ok = playlistDAO.softDelete(playlist.getId());
            Platform.runLater(() -> {
                showLibrary();
                showInfo(ok ? "Đã xóa playlist: " + playlist.getTitle() : "Không xóa được playlist.");
            });
        }).start();
    }

    @FXML private void openRoleDashboard() {
        var user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;
        if (UserRole.admin.equals(user.getRole())) {
            navigate("/fxml/admin-dashboard.fxml", "VIBE Admin");
        } else if (UserRole.artist.equals(user.getRole())) {
            navigate("/fxml/artist-dashboard.fxml", "VIBE Artist");
        }
    }

    private void navigate(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Scene scene = new Scene(loader.load(), 1280, 720);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            Stage stage = (Stage) userDisplayName.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(title);
        } catch (Exception e) {
            log.error("Cannot navigate to {}", fxml, e);
            showInfo("Không mở được dashboard.");
        }
    }

    private Window currentWindow() {
        return userDisplayName != null && userDisplayName.getScene() != null
            ? userDisplayName.getScene().getWindow()
            : null;
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("VIBE");
        alert.setHeaderText(null);
        alert.setContentText(message);
        Window owner = currentWindow();
        if (owner != null) alert.initOwner(owner);
        alert.showAndWait();
    }

    @FXML
    private void handleLogout() {
        player.dispose();
        com.vibe.service.AuthService authService = new com.vibe.service.AuthService();
        authService.logout();

        // Quay về login screen
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/fxml/login.fxml")
            );
            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load(), 1280, 720);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            javafx.stage.Stage stage = (javafx.stage.Stage) userDisplayName.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            log.error("Logout navigation error", e);
        }
    }
}
