package com.vibe.model;

import com.vibe.model.enums.DeviceType;

import java.time.LocalDateTime;

public class PlayHistory {
    private long id;
    private int userId;
    private int songId;
    private LocalDateTime playedAt;
    private int secondsPlayed;
    private DeviceType deviceType;

    // Join
    private String songTitle;
    private String artistName;

    public PlayHistory() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getSongId() { return songId; }
    public void setSongId(int songId) { this.songId = songId; }

    public LocalDateTime getPlayedAt() { return playedAt; }
    public void setPlayedAt(LocalDateTime playedAt) { this.playedAt = playedAt; }

    public int getSecondsPlayed() { return secondsPlayed; }
    public void setSecondsPlayed(int secondsPlayed) { this.secondsPlayed = secondsPlayed; }

    public DeviceType getDeviceType() { return deviceType; }
    public void setDeviceType(DeviceType deviceType) { this.deviceType = deviceType; }

    public String getSongTitle() { return songTitle; }
    public void setSongTitle(String songTitle) { this.songTitle = songTitle; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }
}
