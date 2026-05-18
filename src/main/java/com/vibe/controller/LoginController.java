package com.vibe.controller;

import com.vibe.exception.AuthException;
import com.vibe.model.User;
import com.vibe.model.enums.UserRole;
import com.vibe.service.AuthService;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    /** One-time toast message set by RegisterController after successful registration */
    private static String pendingToast = null;

    public static void setPendingToast(String message) { pendingToast = message; }

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField     passwordText;
    @FXML private Button        btnTogglePwd;
    @FXML private Label         errorLabel;
    @FXML private Label         toastLabel;

    private final AuthService authService = new AuthService();
    private boolean showingPassword = false;

    @FXML
    public void initialize() {
        if (pendingToast != null) {
            showToast(pendingToast);
            pendingToast = null;
        }
    }

    @FXML
    private void togglePassword() {
        showingPassword = !showingPassword;
        if (showingPassword) {
            passwordText.setText(passwordField.getText());
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            passwordText.setVisible(true);
            passwordText.setManaged(true);
            btnTogglePwd.setText("○");
        } else {
            passwordField.setText(passwordText.getText());
            passwordText.setVisible(false);
            passwordText.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            btnTogglePwd.setText("●");
        }
    }

    @FXML
    private void handleLogin() {
        clearError();
        String identifier = emailField.getText().trim();
        String password = showingPassword ? passwordText.getText() : passwordField.getText();

        if (identifier.isEmpty())                     { showError("Vui lòng nhập email hoặc username."); return; }
        if (password.length() < 8)                    { showError("Mật khẩu phải có ít nhất 8 ký tự."); return; }

        try {
            User user = authService.login(identifier, password);
            navigateAfterLogin(user);
        } catch (AuthException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleGoRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/register.fxml"));
            Scene scene = new Scene(loader.load(), 1280, 720);
            addAuthStylesheets(scene);
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
            log.info("Navigated to register screen");
        } catch (Exception e) {
            log.error("Cannot load register.fxml", e);
        }
    }

    @FXML
    private void handleForgotPassword() {
        showToast("Tính năng đang phát triển. Vui lòng liên hệ admin@vibe.com");
    }

    private void navigateAfterLogin(User user) {
        if (UserRole.admin.equals(user.getRole())) {
            navigateTo("/fxml/admin-dashboard.fxml", "VIBE Admin");
        } else if (UserRole.artist.equals(user.getRole())) {
            navigateTo("/fxml/artist-dashboard.fxml", "VIBE Artist");
        } else {
            navigateTo("/fxml/main.fxml", "VIBE");
        }
    }

    private void navigateTo(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Scene scene = new Scene(loader.load(), 1280, 720);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(title);
            log.info("Navigated to {}", fxml);
        } catch (Exception e) {
            log.error("Cannot load {}", fxml, e);
            showError("Không thể tải màn hình: " + e.getMessage());
        }
    }

    private void addAuthStylesheets(Scene scene) {
        java.net.URL s = getClass().getResource("/css/styles.css");
        java.net.URL l = getClass().getResource("/css/login.css");
        if (s != null) scene.getStylesheets().add(s.toExternalForm());
        if (l != null) scene.getStylesheets().add(l.toExternalForm());
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void clearError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void showToast(String message) {
        toastLabel.setText(message);
        toastLabel.setOpacity(1.0);
        toastLabel.setVisible(true);
        toastLabel.setManaged(true);
        FadeTransition fade = new FadeTransition(Duration.seconds(1.5), toastLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setDelay(Duration.seconds(2.5));
        fade.setOnFinished(e -> { toastLabel.setVisible(false); toastLabel.setManaged(false); });
        fade.play();
    }
}
