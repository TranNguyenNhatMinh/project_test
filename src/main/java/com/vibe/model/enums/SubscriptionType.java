package com.vibe.model.enums;

public enum SubscriptionType {
    free, premium;

    public static SubscriptionType from(String value) {
        return valueOf(value.toLowerCase());
    }
}
