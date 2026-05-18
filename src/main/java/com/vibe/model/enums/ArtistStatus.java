package com.vibe.model.enums;

/** Trạng thái tài khoản artist — ánh xạ từ cột is_active + is_verified trong DB */
public enum ArtistStatus {
    pending,   // chờ duyệt
    approved,  // is_active = true
    rejected,  // is_active = false
    suspended; // bị tạm khóa

    public static ArtistStatus from(boolean isActive, boolean isVerified) {
        if (!isActive) return suspended;
        return isVerified ? approved : pending;
    }
}
