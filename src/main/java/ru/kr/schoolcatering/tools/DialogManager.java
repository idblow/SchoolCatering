package ru.kr.schoolcatering.tools;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class DialogManager {

    public static void showInfo(String content) {
        showInfo(null, content);
    }

    public static void showInfo(String title, String content) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title != null ? title : LocaleManager.getString("dialog.info"));
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void showWarning(String content) {
        showWarning(null, content);
    }

    public static void showWarning(String title, String content) {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle(title != null ? title : LocaleManager.getString("dialog.warning"));
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void showError(String content) {
        showError(null, content);
    }

    public static void showError(String title, String content) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title != null ? title : LocaleManager.getString("dialog.error"));
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static boolean showConfirmation(String content) {
        return showConfirmation(null, content);
    }

    public static boolean showConfirmation(String title, String content) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title != null ? title : LocaleManager.getString("dialog.confirmation"));
        alert.setHeaderText(null);
        alert.setContentText(content);

        // Устанавливаем текст кнопок
        ButtonType okButton = new ButtonType(LocaleManager.getString("dialog.ok"));
        ButtonType cancelButton = new ButtonType(LocaleManager.getString("dialog.cancel"));
        alert.getButtonTypes().setAll(okButton, cancelButton);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == okButton;
    }

    public static boolean showYesNoDialog(String content) {
        return showYesNoDialog(null, content);
    }

    public static boolean showYesNoDialog(String title, String content) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title != null ? title : LocaleManager.getString("dialog.confirmation"));
        alert.setHeaderText(null);
        alert.setContentText(content);

        // Устанавливаем текст кнопок Да/Нет
        ButtonType yesButton = new ButtonType(LocaleManager.getString("dialog.yes"));
        ButtonType noButton = new ButtonType(LocaleManager.getString("dialog.no"));
        alert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yesButton;
    }
}