package com.vibe.service;

import com.vibe.dao.UserDAO;
import com.vibe.dto.RegisterDTO;
import com.vibe.exception.AuthException;
import com.vibe.model.User;
import com.vibe.model.enums.SubscriptionType;
import com.vibe.model.enums.UserRole;
import com.vibe.util.PasswordUtil;
import com.vibe.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserDAO userDAO = new UserDAO();

    /** @throws AuthException on bad credentials, disabled account, or DB error */
    public User login(String identifier, String plainPassword) throws AuthException {
        try {
            Optional<User> opt = userDAO.findByEmailOrUsername(identifier);
            if (opt.isEmpty()) {
                log.warn("Login failed — user not found: {}", identifier);
                throw new AuthException(AuthException.Code.INVALID_CREDENTIALS,
                        "Email hoặc mật khẩu không đúng.");
            }
            User user = opt.get();
            if (!user.isActive()) {
                log.warn("Login blocked — account disabled: {}", identifier);
                throw new AuthException(AuthException.Code.ACCOUNT_DISABLED,
                        "Tài khoản của bạn đã bị vô hiệu hóa. Vui lòng liên hệ hỗ trợ.");
            }
            if (!PasswordUtil.verify(plainPassword, user.getPasswordHash())) {
                log.warn("Login failed — wrong password: {}", identifier);
                throw new AuthException(AuthException.Code.INVALID_CREDENTIALS,
                        "Email hoặc mật khẩu không đúng.");
            }
            userDAO.updateLastLogin(user.getId());
            SessionManager.getInstance().setCurrentUser(user);
            log.info("User '{}' logged in (role={})", user.getUsername(), user.getRole());
            return user;
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            log.error("Login error for identifier={}", identifier, e);
            throw new AuthException(AuthException.Code.INVALID_CREDENTIALS,
                    "Đã xảy ra lỗi. Vui lòng thử lại.");
        }
    }

    public void logout() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) log.info("User '{}' logged out", user.getUsername());
        SessionManager.getInstance().clearSession();
    }

    /** @throws AuthException on validation failure or DB error */
    public User register(RegisterDTO dto) throws AuthException {
        if (!isStrongPassword(dto.getPassword())) {
            throw new AuthException(AuthException.Code.WEAK_PASSWORD,
                    "Mật khẩu cần ít nhất 8 ký tự, 1 chữ hoa và 1 số.");
        }
        String email    = dto.getEmail().trim().toLowerCase();
        String username = dto.getUsername().trim().toLowerCase();

        if (userDAO.existsByEmail(email)) {
            throw new AuthException(AuthException.Code.EMAIL_TAKEN, "Email này đã được sử dụng.");
        }
        if (userDAO.existsByUsername(username)) {
            throw new AuthException(AuthException.Code.USERNAME_TAKEN,
                    "Tên người dùng này đã tồn tại.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtil.hash(dto.getPassword()));
        user.setDisplayName(dto.getDisplayName() != null && !dto.getDisplayName().isBlank()
                ? dto.getDisplayName().trim() : dto.getUsername().trim());
        user.setBirthDate(dto.getBirthDate());
        user.setRole(dto.getRole() != null ? dto.getRole() : UserRole.user);
        user.setSubscriptionType(SubscriptionType.free);
        user.setActive(true);
        user.setVerified(false);

        if (UserRole.artist.equals(user.getRole())) {
            user.setArtistBio(dto.getArtistBio());
        }

        int newId = userDAO.save(user);
        if (newId <= 0) {
            throw new AuthException(AuthException.Code.INVALID_CREDENTIALS,
                    "Đăng ký thất bại. Vui lòng thử lại.");
        }
        user.setId(newId);
        log.info("New user registered: {} role={} (id={})", username, user.getRole(), newId);
        return user;
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        return userDAO.findById(userId)
                .map(user -> {
                    if (!PasswordUtil.verify(oldPassword, user.getPasswordHash())) return false;
                    if (!isStrongPassword(newPassword)) return false;
                    return userDAO.updatePassword(userId, PasswordUtil.hash(newPassword));
                })
                .orElse(false);
    }

    private boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) return false;
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        return hasUpper && hasDigit;
    }
}
