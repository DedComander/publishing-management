package ru.kafpin10.lab_6kursovic;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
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
            messageLabel.setText("Введите номер телефона и пароль");
            return;
        }

        if (userDAO.authenticate(phone, password)) {
            User user = userDAO.findByPhone(phone).orElse(null);
            if (user != null) {
                openMainWindow(user);
            } else {
                messageLabel.setText("Пользователь не найден");
            }
        } else {
            messageLabel.setText("Неверный номер телефона или пароль");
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("main_view.fxml"));
            Scene scene = new Scene(loader.load(), 1400, 600);
            scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

            MainController controller = loader.getController();
            controller.setCurrentUser(user);    // ✅ главное – передаём пользователя

            Session.setCurrentUser(user);       // сохраняем в сессии для других окон

            Stage stage = (Stage) phoneField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Издательство - Система управления заказами");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Ошибка загрузки главного окна: " + e.getMessage());
        }
    }
}