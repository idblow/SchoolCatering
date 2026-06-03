package ru.kr.schoolcatering.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.kr.schoolcatering.Service.AuthService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.io.IOException;

public class LoginController {
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    private int currentLanguageIndex = 0;
    @FXML
    private Label titleLabel;
    @FXML
    private Label subtitleLabel;
    @FXML
    private Label loginLabel;
    @FXML
    private Label passwordLabel;
    @FXML
    private Label labelError;
    @FXML
    private TextField loginTF;
    @FXML
    private Button loginButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Button langButton;

    @FXML
    private PasswordField passwordTF;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        updateTexts();
        logger.info("Окно входа инициализировано");
    }
    private void updateTexts() {
        titleLabel.setText(LocaleManager.getString("app.title"));
        subtitleLabel.setText(LocaleManager.getString("login.subtitle"));
        loginLabel.setText(LocaleManager.getString("login.username"));
        passwordLabel.setText(LocaleManager.getString("login.password"));
        loginButton.setText(LocaleManager.getString("button.login"));
        cancelButton.setText(LocaleManager.getString("button.cancel"));
        labelError.setText(LocaleManager.getString("login.error"));
    }
    @FXML
    private void switchLanguage() {

        currentLanguageIndex = (currentLanguageIndex + 1) % 3;

        if (currentLanguageIndex == 0) {
            LocaleManager.setLocale(LocaleManager.RUSSIAN);
            langButton.setText("RU");
            logger.info("Язык переключен на русский");
        } else if (currentLanguageIndex == 1) {
            LocaleManager.setLocale(LocaleManager.ENGLISH);
            langButton.setText("ENG");
            logger.info("Language switched to English");
        } else {
            LocaleManager.setLocale(LocaleManager.TURKISH);
            langButton.setText("TR");
            logger.info("Dil Türkçe'ye değiştirildi");
        }

        updateTexts();
    }
    @FXML
    private void onLoginClick() throws IOException {
        String login = loginTF.getText();
        String password = passwordTF.getText();

        if (login.isEmpty() || password.isEmpty()) {
            labelError.setText(LocaleManager.getString("login.empty"));
            labelError.setVisible(true);
            return;
        }

        boolean access = authService.login(login, password);

        if (access) {
            labelError.setVisible(false);
            logger.info("Пользователь {} успешно вошел в систему", login);
            openMainWindow();
        } else {
            labelError.setText(LocaleManager.getString("login.error"));
            labelError.setVisible(true);
            logger.warn("Неудачная попытка входа для пользователя {}", login);
        }
    }

    @FXML
    private void onCanselClick() {
        logger.info("Приложение закрыто пользователем");
        Platform.exit();
    }

    private void openMainWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kr/schoolcatering/main-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginTF.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setMaximized(true);
            stage.setScene(scene);
            stage.setTitle(LocaleManager.getString("app.title"));
            stage.show();

        } catch (IOException e) {
            logger.error("Ошибка загрузки главного окна: {}", e.getMessage());
            DialogManager.showError(LocaleManager.getString("common.error"),
                    "Не удалось загрузить главное окно: " + e.getMessage());
        }
    }
}