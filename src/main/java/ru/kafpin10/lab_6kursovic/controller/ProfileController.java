package ru.kafpin10.lab_6kursovic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import ru.kafpin10.lab_6kursovic.model.Author;
import ru.kafpin10.lab_6kursovic.model.Client;
import ru.kafpin10.lab_6kursovic.Session;
import ru.kafpin10.lab_6kursovic.model.User;
import ru.kafpin10.lab_6kursovic.dao.ClientDAO;
import ru.kafpin10.lab_6kursovic.dao.AuthorDAO;
import ru.kafpin10.lab_6kursovic.impl.ClientDAOImpl;
import ru.kafpin10.lab_6kursovic.impl.AuthorDAOImpl;
import ru.kafpin10.lab_6kursovic.service.PaymentService;
import ru.kafpin10.lab_6kursovic.service.impl.PaymentServiceImpl;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ProfileController {

    @FXML private Label nameLabel;
    @FXML private Label phoneLabel;
    @FXML private Label roleLabel;
    @FXML private Label balanceLabel;
    @FXML private TextField rechargeAmount;
    @FXML private ListView<String> historyList;
    @FXML private ImageView avatarView;
    @FXML private Button rechargeButton;

    private final PaymentService paymentService = new PaymentServiceImpl();
    private final ClientDAO clientDAO = new ClientDAOImpl();
    private final AuthorDAO authorDAO = new AuthorDAOImpl();
    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = Session.getCurrentUser();
        if (currentUser == null) return;

        // Скрываем кнопку пополнения для автора
        if ("AUTHOR".equals(currentUser.getRole())) {
            rechargeButton.setVisible(false);
            rechargeAmount.setVisible(false);
        }

        if ("CLIENT".equals(currentUser.getRole())) {
            loadClientProfile();
        } else if ("AUTHOR".equals(currentUser.getRole())) {
            loadAuthorProfile();
        }

        updateBalanceDisplay();
        loadAvatar();
    }

    private void loadClientProfile() {
        Client client = clientDAO.findById(currentUser.getRelatedId()).orElse(null);
        if (client != null) {
            nameLabel.setText(client.getFullName());
            phoneLabel.setText(client.getPhone());
            roleLabel.setText("Клиент");
        }
    }

    private void loadAuthorProfile() {
        Author author = authorDAO.findById(currentUser.getRelatedId()).orElse(null);
        if (author != null) {
            nameLabel.setText(author.getFullName());
            phoneLabel.setText(author.getPhone());
            roleLabel.setText("Автор");
        }
    }

    private void updateBalanceDisplay() {
        BigDecimal balance;
        if ("CLIENT".equals(currentUser.getRole())) {
            balance = paymentService.getClientBalance(currentUser.getRelatedId());
        } else {
            balance = paymentService.getAuthorBalance(currentUser.getRelatedId());
        }
        balanceLabel.setText(String.format("%,.2f ₽", balance));
    }

    @FXML
    private void handleRecharge() {
        try {
            BigDecimal amount = new BigDecimal(rechargeAmount.getText().trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showError("Сумма должна быть положительной");
                return;
            }

            boolean success;
            if ("CLIENT".equals(currentUser.getRole())) {
                success = paymentService.addClientBalance(currentUser.getRelatedId(), amount);
            } else {
                // Автор не может пополнять баланс
                showError("Автор не может пополнять баланс");
                return;
            }

            if (success) {
                updateBalanceDisplay();
                historyList.getItems().add(0, "Пополнение на " + amount + " ₽");
                rechargeAmount.clear();
                showInfo("Баланс успешно пополнен!");
            } else {
                showError("Ошибка пополнения баланса");
            }
        } catch (NumberFormatException e) {
            showError("Введите корректную сумму");
        }
    }

    @FXML
    private void handleUploadAvatar() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите изображение аватара");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File selectedFile = fileChooser.showOpenDialog(avatarView.getScene().getWindow());
        if (selectedFile != null) {
            try {
                String fileName = "avatar_" + currentUser.getRole().toLowerCase() + "_" + currentUser.getRelatedId() + getExtension(selectedFile.getName());
                Path destPath = Paths.get("avatars", fileName);
                File destDir = destPath.getParent().toFile();
                if (!destDir.exists()) destDir.mkdirs();

                try (FileInputStream fis = new FileInputStream(selectedFile);
                     FileOutputStream fos = new FileOutputStream(destPath.toFile())) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = fis.read(buffer)) != -1) {
                        fos.write(buffer, 0, len);
                    }
                }

                String relativePath = "avatars/" + fileName;
                saveAvatarPathToDB(relativePath);
                avatarView.setImage(new Image(new FileInputStream(destPath.toFile())));
                showInfo("Аватар успешно загружен!");

            } catch (IOException e) {
                e.printStackTrace();
                showError("Не удалось сохранить аватар");
            }
        }
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex > 0) ? fileName.substring(dotIndex) : ".png";
    }

    private void saveAvatarPathToDB(String path) {
        String table = "CLIENT".equals(currentUser.getRole()) ? "clients" : "authors";
        String idCol = "CLIENT".equals(currentUser.getRole()) ? "client_id" : "author_id";

        String sql = "UPDATE publishing." + table + " SET avatar_path = ? WHERE " + idCol + " = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, path);
            stmt.setLong(2, currentUser.getRelatedId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadAvatar() {
        String table = "CLIENT".equals(currentUser.getRole()) ? "clients" : "authors";
        String idCol = "CLIENT".equals(currentUser.getRole()) ? "client_id" : "author_id";

        String sql = "SELECT avatar_path FROM publishing." + table + " WHERE " + idCol + " = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, currentUser.getRelatedId());
            var rs = stmt.executeQuery();
            if (rs.next()) {
                String path = rs.getString("avatar_path");
                if (path != null && !path.isEmpty()) {
                    File file = new File(path);
                    if (file.exists()) {
                        avatarView.setImage(new Image(new FileInputStream(file)));
                    } else {
                        var url = getClass().getResource("/" + path);
                        if (url != null) avatarView.setImage(new Image(url.toString()));
                    }
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}