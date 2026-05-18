package com.vibe.service;

import com.vibe.dao.AlbumDAO;
import com.vibe.dao.PlaylistDAO;
import com.vibe.dao.SongDAO;
import com.vibe.dao.UserDAO;
import com.vibe.model.Album;
import com.vibe.model.Playlist;
import com.vibe.model.Song;
import com.vibe.model.User;

import java.util.List;

public class SearchService {

    private final SongDAO     songDAO     = new SongDAO();
    private final AlbumDAO    albumDAO    = new AlbumDAO();
    private final PlaylistDAO playlistDAO = new PlaylistDAO();
    private final UserDAO     userDAO     = new UserDAO();

    public record SearchResult(
        List<Song>     songs,
        List<Album>    albums,
        List<Playlist> playlists,
        List<User>     artists
    ) {}

    public SearchResult search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return new SearchResult(List.of(), List.of(), List.of(), List.of());
        }
        String kw = keyword.trim();
        List<Song>     songs     = songDAO.search(kw);
        List<Album>    albums    = albumDAO.search(kw);
        List<Playlist> playlists = playlistDAO.search(kw);
        List<User>     artists   = userDAO.searchByDisplayName(kw);
        return new SearchResult(songs, albums, playlists, artists);
    }

    public List<Song>     searchSongs(String kw)     { return songDAO.search(kw); }
    public List<Album>    searchAlbums(String kw)    { return albumDAO.search(kw); }
    public List<Playlist> searchPlaylists(String kw) { return playlistDAO.search(kw); }
    public List<User>     searchArtists(String kw)   { return userDAO.searchByDisplayName(kw); }
}
