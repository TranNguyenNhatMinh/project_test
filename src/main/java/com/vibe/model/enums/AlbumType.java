package com.vibe.model.enums;

public enum AlbumType {
    album, single, ep, compilation;

    public static AlbumType from(String value) {
        return valueOf(value.toLowerCase());
    }
}
