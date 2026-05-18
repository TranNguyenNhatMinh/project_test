package com.vibe.service;

import com.vibe.dao.SongDAO;
import com.vibe.model.Song;
import com.vibe.util.SessionManager;
import javafx.beans.property.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Singleton service quản lý phát nhạc toàn app */
public class MusicPlayerService {

    private static final Logger log = LoggerFactory.getLogger(MusicPlayerService.class);
    private static volatile MusicPlayerService instance;

    private MediaPlayer mediaPlayer;
    private final SongDAO songDAO = new SongDAO();

    // Queue
    private final List<Song> queue = new ArrayList<>();
    private int currentIndex = -1;
    private boolean shuffle = false;
    private boolean repeat  = false;

    // Observable state cho UI binding
    private final ObjectProperty<Song>    currentSong      = new SimpleObjectProperty<>();
    private final BooleanProperty         playing          = new SimpleBooleanProperty(false);
    private final DoubleProperty          progress         = new SimpleDoubleProperty(0);
    private final DoubleProperty          volume           = new SimpleDoubleProperty(0.8);
    private final StringProperty          currentTimeLabel = new SimpleStringProperty("0:00");
    private final StringProperty          totalTimeLabel   = new SimpleStringProperty("0:00");

    private MusicPlayerService() {}

    public static MusicPlayerService getInstance() {
        if (instance == null) {
            synchronized (MusicPlayerService.class) {
                if (instance == null) instance = new MusicPlayerService();
            }
        }
        return instance;
    }

    // ── Playback ─────────────────────────────────────────────

    public void play(Song song) {
        if (song == null) return;
        stopCurrentPlayer();

        String fileUri = resolveUri(song.getFileUrl());
        if (fileUri == null) {
            log.warn("File not found for song id={} url={}", song.getId(), song.getFileUrl());
            return;
        }

        try {
            Media media = new Media(fileUri);
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setVolume(volume.get());

            mediaPlayer.setOnReady(() -> {
                totalTimeLabel.set(formatDuration(mediaPlayer.getTotalDuration()));
                mediaPlayer.play();
                playing.set(true);
            });

            mediaPlayer.currentTimeProperty().addListener((obs, oldT, newT) -> {
                Duration total = mediaPlayer.getTotalDuration();
                if (total != null && total.toSeconds() > 0) {
                    progress.set(newT.toSeconds() / total.toSeconds());
                }
                currentTimeLabel.set(formatDuration(newT));
            });

            mediaPlayer.setOnEndOfMedia(this::handleEndOfMedia);
            mediaPlayer.setOnError(() -> log.error("MediaPlayer error: {}", mediaPlayer.getError()));

            currentSong.set(song);

            // Tăng play_count và ghi lịch sử bất đồng bộ
            new Thread(() -> {
                songDAO.incrementPlayCount(song.getId());
                if (SessionManager.getInstance().isLoggedIn()) {
                    // PlayHistoryDAO có thể ghi thêm ở đây
                }
            }).start();

        } catch (Exception e) {
            log.error("Cannot create MediaPlayer for song id={}", song.getId(), e);
        }
    }

    public void resume() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
            playing.set(true);
        }
    }

    public void pause() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
            playing.set(false);
        }
    }

    public void togglePlayPause() {
        if (playing.get()) pause(); else resume();
    }

    public void next() {
        if (queue.isEmpty()) return;
        if (shuffle) {
            currentIndex = (int) (Math.random() * queue.size());
        } else {
            currentIndex = (currentIndex + 1) % queue.size();
        }
        play(queue.get(currentIndex));
    }

    public void previous() {
        if (queue.isEmpty()) return;
        // Nếu đã phát hơn 3 giây thì restart bài hiện tại
        if (mediaPlayer != null && mediaPlayer.getCurrentTime().toSeconds() > 3) {
            seek(0);
            return;
        }
        currentIndex = (currentIndex - 1 + queue.size()) % queue.size();
        play(queue.get(currentIndex));
    }

    public void seek(double fraction) {
        if (mediaPlayer != null) {
            Duration total = mediaPlayer.getTotalDuration();
            if (total != null) {
                mediaPlayer.seek(total.multiply(fraction));
            }
        }
    }

    public void setVolume(double vol) {
        volume.set(vol);
        if (mediaPlayer != null) mediaPlayer.setVolume(vol);
    }

    // ── Queue management ─────────────────────────────────────

    public void setQueue(List<Song> songs, int startIndex) {
        queue.clear();
        queue.addAll(songs);
        currentIndex = startIndex;
        if (!songs.isEmpty() && startIndex < songs.size()) {
            play(songs.get(startIndex));
        }
    }

    public void addToQueue(Song song) {
        queue.add(song);
    }

    public void toggleShuffle() {
        shuffle = !shuffle;
    }

    public void toggleRepeat() {
        repeat = !repeat;
    }

    // ── Internal ─────────────────────────────────────────────

    private void handleEndOfMedia() {
        playing.set(false);
        if (repeat) {
            seek(0);
            resume();
        } else if (currentIndex < queue.size() - 1) {
            next();
        }
    }

    private void stopCurrentPlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
            playing.set(false);
        }
    }

    /** Chuyển đổi đường dẫn file sang URI mà MediaPlayer có thể đọc */
    private String resolveUri(String fileUrl) {
        if (fileUrl == null) return null;
        if (fileUrl.startsWith("http") || fileUrl.startsWith("file:")) return fileUrl;
        // Thử load từ classpath resources
        var resource = getClass().getResource(fileUrl);
        if (resource != null) return resource.toExternalForm();
        // Thử load từ filesystem tuyệt đối
        File f = new File(fileUrl);
        if (f.exists()) return f.toURI().toString();
        return null;
    }

    private String formatDuration(Duration d) {
        if (d == null || d.isUnknown()) return "0:00";
        int total = (int) d.toSeconds();
        return String.format("%d:%02d", total / 60, total % 60);
    }

    public void dispose() {
        stopCurrentPlayer();
    }

    // ── Property accessors cho binding ───────────────────────
    public ObjectProperty<Song>  currentSongProperty()      { return currentSong; }
    public BooleanProperty       playingProperty()          { return playing; }
    public DoubleProperty        progressProperty()         { return progress; }
    public DoubleProperty        volumeProperty()           { return volume; }
    public StringProperty        currentTimeLabelProperty() { return currentTimeLabel; }
    public StringProperty        totalTimeLabelProperty()   { return totalTimeLabel; }

    public Song    getCurrentSong() { return currentSong.get(); }
    public boolean isPlaying()      { return playing.get(); }
    public boolean isShuffle()      { return shuffle; }
    public boolean isRepeat()       { return repeat; }
    public List<Song> getQueue()    { return Collections.unmodifiableList(queue); }
}
