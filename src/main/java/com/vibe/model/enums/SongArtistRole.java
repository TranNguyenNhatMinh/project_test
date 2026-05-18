package com.vibe.model.enums;

public enum SongArtistRole {
    main, featured, producer, remixer;

    public static SongArtistRole from(String value) {
        return valueOf(value.toLowerCase());
    }
}
