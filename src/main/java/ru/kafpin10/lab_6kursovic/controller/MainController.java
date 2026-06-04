package ru.kafpin10.lab_6kursovic.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.kafpin10.lab_6kursovic.Session;
import ru.kafpin10.lab_6kursovic.model.User;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.io.IOException;

public class MainController {

    @FXML private VBox contentArea;
    @FXML private Button ordersButton;
    @FXML private Button clientsButton;
    @FXML private Button authorsButton;
    @FXML private Button paymentsButton;
    @FXML private Button profileButton;
    @FXML private Button logoutButton;
    @FXML private Label roleLabel;

    private User currentUser;
    private static final String RESOURCE_PREFIX = "/ru/kafpin10/lab_6kursovic/";

    @FXML
    public void initialize() {

    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        applyPermissions();

        if (ordersButton != null && ordersButton.isVisible()) {
            handleOrders();
        }
    }

    private void applyPermissions() {
        if (currentUser == null) {
            showAllButtons(false);
            roleLabel.setText("");
            return;
        }

        String role = currentUser.getRole();
        showAllButtons(false);

        switch (role) {
            case "ADMIN":
                ordersButton.setVisible(true);
                clientsButton.setVisible(true);
                authorsButton.setVisible(true);
                paymentsButton.setVisible(true);
                profileButton.setVisible(true);
                roleLabel.setText("Роль: АДМИНИСТРАТОР");
                break;
            case "CLIENT":
                ordersButton.setVisible(true);
                profileButton.setVisible(true);
                roleLabel.setText("Роль: КЛИЕНТ");
                break;
            case "AUTHOR":
                ordersButton.setVisible(true);
                profileButton.setVisible(true);
                roleLabel.setText("Роль: АВТОР");
                break;
        }
    }

    private void showAllButtons(boolean visible) {
        if (ordersButton != null) ordersButton.setVisible(visible);
        if (clientsButton != null) clientsButton.setVisible(visible);
        if (authorsButton != null) authorsButton.setVisible(visible);
        if (paymentsButton != null) paymentsButton.setVisible(visible);
        if (profileButton != null) profileButton.setVisible(visible);
    }

    @FXML private void handleOrders() { loadView("orders_view.fxml"); }
    @FXML private void handleClients() { loadView("clients_view.fxml"); }
    @FXML private void handleAuthors() { loadView("authors_view.fxml"); }
    @FXML private void handlePayments() { loadView("payments_view.fxml"); }
    @FXML private void handleProfile() { loadView("profile_view.fxml"); }

    @FXML
    private void handleLogout() {
        Session.clear();
        DatabaseManager.getInstance().disconnect();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kafpin10/lab_6kursovic/login_view.fxml"));
            Stage stage = (Stage) contentArea.getScene().getWindow();
            Scene scene = new Scene(loader.load(), 400, 300);
            var cssUrl = getClass().getResource(RESOURCE_PREFIX + "styles.css");
            if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Вход в систему");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadView(String fxmlFile) {
        try {
            VBox view = FXMLLoader.load(getClass().getResource(RESOURCE_PREFIX + fxmlFile));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Не удалось загрузить: " + fxmlFile);
        }
    }
}