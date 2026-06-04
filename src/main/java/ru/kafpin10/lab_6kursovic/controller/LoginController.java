package ru.kafpin10.lab_6kursovic.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.kafpin10.lab_6kursovic.Session;
import ru.kafpin10.lab_6kursovic.model.User;
import ru.kafpin10.lab_6kursovic.impl.UserDAOImpl;

public class LoginController {

    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final UserDAOImpl userDAO = new UserDAOImpl();

    @FXML
    private void handleLogin() {
        String phone = phoneField.getText().trim();
        String password = passwordField.getText();

        if (phone.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Введите логин и пароль");
            return;
        }

        try {
            User user = userDAO.findByPhone(phone).orElse(null);
            if (user == null) {
                messageLabel.setText("Пользователь не найден");
                return;
            }

            if (!password.equals(user.getPasswordHash())) {
                messageLabel.setText("Неверный пароль");
                return;
            }

            if (!user.getIsActive()) {
                messageLabel.setText("Учётная запись заблокирована");
                return;
            }

            Session.setCurrentUser(user);
            openMainWindow(user);

        } catch (Exception e) {
            messageLabel.setText("Ошибка входа: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClear() {
        phoneField.clear();
        passwordField.clear();
        messageLabel.setText("");
    }

    private void openMainWindow(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kafpin10/lab_6kursovic/main_view.fxml"));
            Scene scene = new Scene(loader.load(), 1400, 600);
            var cssUrl = getClass().getResource("/ru/kafpin10/lab_6kursovic/styles.css");
            if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());

            MainController controller = loader.getController();
            controller.setCurrentUser(user);

            Stage stage = (Stage) phoneField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Издательство — " + user.getRole());
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Ошибка загрузки главного окна: " + e.getMessage());
        }
    }
}