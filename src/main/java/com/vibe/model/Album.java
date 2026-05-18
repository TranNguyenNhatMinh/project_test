package com.vibe.model;

import com.vibe.model.enums.AlbumType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Album {
    private int id;
    private int artistId;
    private String title;
    private String coverUrl;
    private AlbumType albumType;
    private LocalDate releaseDate;
    private int totalTracks;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;

    // Join
    private String artistName;

    public Album() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getArtistId() { return artistId; }
    public void setArtistId(int artistId) { this.artistId = artistId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public AlbumType getAlbumType() { return albumType; }
    public void setAlbumType(AlbumType albumType) { this.albumType = albumType; }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public int getTotalTracks() { return totalTracks; }
    public void setTotalTracks(int totalTracks) { this.totalTracks = totalTracks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }

    @Override
    public String toString() {
        return "Album{id=" + id + ", title='" + title + "', artist='" + artistName + "'}";
    }
}
