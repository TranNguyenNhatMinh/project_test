package com.vibe.controller;

import com.vibe.dto.RegisterDTO;
import com.vibe.exception.AuthException;
import com.vibe.model.enums.UserRole;
import com.vibe.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.regex.Pattern;

public class RegisterController {

    private static final Logger log = LoggerFactory.getLogger(RegisterController.class);
    private static final Pattern EMAIL_RE =
            Pattern.compile("^[\\w.+\\-]+@[a-zA-Z0-9\\-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern USERNAME_RE =
            Pattern.compile("^[a-zA-Z0-9_]{3,30}$");

    @FXML private TextField     usernameField;
    @FXML private TextField     displayNameField;
    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField     passwordText;
    @FXML private Button        btnTogglePwd;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField     confirmPasswordText;
    @FXML private Button        btnToggleConfirm;
    @FXML private DatePicker    birthDatePicker;
    @FXML private RadioButton   rbListener;
    @FXML private RadioButton   rbArtist;
    @FXML private VBox          artistBioSection;
    @FXML private TextArea      artistBioField;
    @FXML private Label         errorLabel;

    private final AuthService authService = new AuthService();
    private boolean showingPassword = false;
    private boolean showingConfirm  = false;

    @FXML
    public void initialize() {
        ToggleGroup roleGroup = new ToggleGroup();
        rbListener.setToggleGroup(roleGroup);
        rbArtist.setToggleGroup(roleGroup);
    }

    @FXML
    private void onRoleChanged() {
        boolean artist = rbArtist.isSelected();
        artistBioSection.setVisible(artist);
        artistBioSection.setManaged(artist);
    }

    @FXML
    private void togglePassword() {
        showingPassword = !showingPassword;
        swap(passwordField, passwordText, btnTogglePwd, showingPassword);
    }

    @FXML
    private void toggleConfirm() {
        showingConfirm = !showingConfirm;
        swap(confirmPasswordField, confirmPasswordText, btnToggleConfirm, showingConfirm);
    }

    private void swap(PasswordField pf, TextField tf, Button btn, boolean showText) {
        if (showText) {
            tf.setText(pf.getText());
            pf.setVisible(false);  pf.setManaged(false);
            tf.setVisible(true);   tf.setManaged(true);
            btn.setText("○");
        } else {
            pf.setText(tf.getText());
            tf.setVisible(false);  tf.setManaged(false);
            pf.setVisible(true);   pf.setManaged(true);
            btn.setText("●");
        }
    }

    @FXML
    private void handleRegister() {
        clearError();

        String username    = usernameField.getText().trim();
        String displayName = displayNameField.getText().trim();
        String email       = emailField.getText().trim();
        String password    = showingPassword ? passwordText.getText() : passwordField.getText();
        String confirm     = showingConfirm  ? confirmPasswordText.getText() : confirmPasswordField.getText();
        LocalDate birthDate = birthDatePicker.getValue();

        if (username.isEmpty()) { showError("Vui lòng nhập tên người dùng."); return; }
        if (!USERNAME_RE.matcher(username).matches()) {
            showError("Tên người dùng chỉ chứa chữ, số, dấu gạch dưới (3–30 ký tự)."); return;
        }
        if (email.isEmpty())                         { showError("Vui lòng nhập email."); return; }
        if (!EMAIL_RE.matcher(email).matches())       { showError("Email không hợp lệ."); return; }
        if (password.length() < 8)                   { showError("Mật khẩu phải có ít nhất 8 ký tự."); return; }
        if (!password.equals(confirm))               { showError("Mật khẩu xác nhận không khớp."); return; }

        RegisterDTO dto = new RegisterDTO();
        dto.setUsername(username);
        dto.setEmail(email);
        dto.setPassword(password);
        dto.setDisplayName(displayName.isEmpty() ? username : displayName);
        dto.setBirthDate(birthDate);
        dto.setRole(rbArtist.isSelected() ? UserRole.artist : UserRole.user);
        if (rbArtist.isSelected()) dto.setArtistBio(artistBioField.getText().trim());

        try {
            authService.register(dto);
            navigateToLogin("Đăng ký thành công! Hãy đăng nhập.");
        } catch (AuthException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleGoLogin() {
        navigateToLogin(null);
    }

    private void navigateToLogin(String toast) {
        try {
            if (toast != null) LoginController.setPendingToast(toast);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Scene scene = new Scene(loader.load(), 1280, 720);
            addAuthStylesheets(scene);
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
            log.info("Navigated to login screen");
        } catch (Exception e) {
            log.error("Cannot navigate to login", e);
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
}
