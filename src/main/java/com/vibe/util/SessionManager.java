package com.vibe.util;

import com.vibe.model.User;

/** Singleton lưu trạng thái đăng nhập trong suốt vòng đời ứng dụng */
public class SessionManager {

    private static volatile SessionManager instance;
    private User currentUser;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager();
                }
            }
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public void clearSession() {
        this.currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return isLoggedIn() && currentUser.isAdmin();
    }

    public boolean isArtist() {
        return isLoggedIn() && currentUser.isArtist();
    }

    public boolean isPremium() {
        return isLoggedIn() && currentUser.isPremium();
    }
}
