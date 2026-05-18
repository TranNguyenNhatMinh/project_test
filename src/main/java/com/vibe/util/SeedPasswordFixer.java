package com.vibe.util;

import com.vibe.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.PreparedStatement;

/** Chạy 1 lần để update password hash đúng cho tất cả seed users */
public class SeedPasswordFixer {
    public static void main(String[] args) throws Exception {
        String password = "Vibe@2024";
        String hash = PasswordUtil.hash(password);
        System.out.println("Hash generated: " + hash);

        String sql = "UPDATE users SET password_hash = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hash);
            int rows = ps.executeUpdate();
            System.out.println("Updated " + rows + " users. Password: " + password);
        }
        DatabaseConfig.shutdown();
    }
}
