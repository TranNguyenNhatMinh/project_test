package com.vibe.model;

public class DashboardStats {
    private int userCount;
    private int artistCount;
    private int songCount;
    private int albumCount;
    private int playlistCount;
    private long totalPlays;
    private double revenue;

    public int getUserCount() { return userCount; }
    public void setUserCount(int userCount) { this.userCount = userCount; }

    public int getArtistCount() { return artistCount; }
    public void setArtistCount(int artistCount) { this.artistCount = artistCount; }

    public int getSongCount() { return songCount; }
    public void setSongCount(int songCount) { this.songCount = songCount; }

    public int getAlbumCount() { return albumCount; }
    public void setAlbumCount(int albumCount) { this.albumCount = albumCount; }

    public int getPlaylistCount() { return playlistCount; }
    public void setPlaylistCount(int playlistCount) { this.playlistCount = playlistCount; }

    public long getTotalPlays() { return totalPlays; }
    public void setTotalPlays(long totalPlays) { this.totalPlays = totalPlays; }

    public double getRevenue() { return revenue; }
    public void setRevenue(double revenue) { this.revenue = revenue; }
}
