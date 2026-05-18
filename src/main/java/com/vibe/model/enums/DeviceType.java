package com.vibe.model.enums;

public enum DeviceType {
    desktop, mobile, web, tv;

    public static DeviceType from(String value) {
        if (value == null) return null;
        return valueOf(value.toLowerCase());
    }
}
