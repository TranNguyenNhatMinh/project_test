package com.vibe.model.enums;

public enum UserRole {
    admin, artist, user;

    public static UserRole from(String value) {
        return valueOf(value.toLowerCase());
    }
}
