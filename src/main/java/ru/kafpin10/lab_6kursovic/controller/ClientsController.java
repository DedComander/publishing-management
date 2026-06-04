package ru.kafpin10.lab_6kursovic.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import ru.kafpin10.lab_6kursovic.model.Client;
import ru.kafpin10.lab_6kursovic.impl.ClientDAOImpl;

import java.util.Optional;

public class ClientsController {

    @FXML private TableView<Client> clientsTable;
    @FXML private TableColumn<Client, Long> colId;
    @FXML private TableColumn<Client, String> colType;
    @FXML private TableColumn<Client, String> colFullName;
    @FXML private TableColumn<Client, String> colPhone;
    @FXML private TableColumn<Client, String> colEmail;
    @FXML private TableColumn<Client, String> colInn;
    @FXML private TextField searchField;

    private ClientDAOImpl clientDAO;
    private ObservableList<Client> clientList;

    @FXML
    public void initialize() {
        clientDAO = new ClientDAOImpl();

        colId.setCellValueFactory(new PropertyValueFactory<>("clientId"));
        colType.setCellValueFactory(new PropertyValueFactory<>("clientType"));
        colFullName.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFullName() != null ?
                        cellData.getValue().getFullName() : cellData.getValue().getCompanyName()));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colInn.setCellValueFactory(new PropertyValueFactory<>("inn"));

        loadClients();
    }

    private void loadClients() {
        clientList = FXCollections.observableArrayList(clientDAO.findAll());
        clientsTable.setItems(clientList);
    }

    @FXML
    private void handleSearch() {
        String text = searchField.getText().toLowerCase();
        if (text.isEmpty()) {
            loadClients();
            return;
        }
        ObservableList<Client> filtered = FXCollections.observableArrayList();
        for (Client c : clientDAO.findAll()) {
            String name = (c.getFullName() != null) ? c.getFullName().toLowerCase() : "";
            String company = (c.getCompanyName() != null) ? c.getCompanyName().toLowerCase() : "";
            String email = (c.getEmail() != null) ? c.getEmail().toLowerCase() : "";
            String inn = (c.getInn() != null) ? c.getInn().toLowerCase() : "";
            if (name.contains(text) || company.contains(text) || email.contains(text) || inn.contains(text)) {
                filtered.add(c);
            }
        }
        clientsTable.setItems(filtered);
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadClients();
    }

    @FXML
    private void handleRefresh() {
        loadClients();
    }

    @FXML
    private void handleAddClient() {
        Dialog<Client> dialog = createClientDialog(null);
        Optional<Client> result = dialog.showAndWait();
        result.ifPresent(client -> {
            Client created = clientDAO.create(client);
            if (created != null) {
                loadClients();
                showInfo("Клиент добавлен");
            } else {
                showError("Не удалось добавить клиента");
            }
        });
    }

    @FXML
    private void handleEditClient() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите клиента для редактирования");
            return;
        }

        Dialog<Client> dialog = createClientDialog(selected);
        Optional<Client> result = dialog.showAndWait();
        result.ifPresent(client -> {
            boolean updated = clientDAO.update(client);
            if (updated) {
                loadClients();
                showInfo("Клиент обновлён");
            } else {
                showError("Не удалось обновить клиента");
            }
        });
    }

    @FXML
    private void handleDeleteClient() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите клиента для удаления");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Удаление клиента");
        confirm.setHeaderText("Удалить клиента?");
        confirm.setContentText("Вы уверены, что хотите удалить " +
                (selected.getFullName() != null ? selected.getFullName() : selected.getCompanyName()));
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean deleted = clientDAO.delete(selected.getClientId());
                if (deleted) {
                    loadClients();
                    showInfo("Клиент удалён");
                } else {
                    showError("Не удалось удалить клиента");
                }
            }
        });
    }

    private Dialog<Client> createClientDialog(Client existing) {
        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Добавление клиента" : "Редактирование клиента");

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        ComboBox<String> typeCombo = new ComboBox<>(FXCollections.observableArrayList("INDIVIDUAL", "COMPANY"));
        typeCombo.setValue(existing != null ? existing.getClientType() : "INDIVIDUAL");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("ФИО (для физлица)");

        TextField companyNameField = new TextField();
        companyNameField.setPromptText("Название компании");

        TextField innField = new TextField();
        innField.setPromptText("ИНН");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Телефон");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        TextField addressField = new TextField();
        addressField.setPromptText("Адрес");

        TextField contactField = new TextField();
        contactField.setPromptText("Контактное лицо");

        if (existing != null) {
            fullNameField.setText(existing.getFullName());
            companyNameField.setText(existing.getCompanyName());
            innField.setText(existing.getInn());
            phoneField.setText(existing.getPhone());
            emailField.setText(existing.getEmail());
            addressField.setText(existing.getAddress());
            contactField.setText(existing.getContactPerson());
        }

        grid.add(new Label("Тип:"), 0, 0);
        grid.add(typeCombo, 1, 0);
        grid.add(new Label("ФИО:"), 0, 1);
        grid.add(fullNameField, 1, 1);
        grid.add(new Label("Компания:"), 0, 2);
        grid.add(companyNameField, 1, 2);
        grid.add(new Label("ИНН:"), 0, 3);
        grid.add(innField, 1, 3);
        grid.add(new Label("Телефон:"), 0, 4);
        grid.add(phoneField, 1, 4);
        grid.add(new Label("Email:"), 0, 5);
        grid.add(emailField, 1, 5);
        grid.add(new Label("Адрес:"), 0, 6);
        grid.add(addressField, 1, 6);
        grid.add(new Label("Контакт:"), 0, 7);
        grid.add(contactField, 1, 7);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return new Client(
                        existing != null ? existing.getClientId() : null,
                        typeCombo.getValue(),
                        fullNameField.getText(),
                        companyNameField.getText(),
                        innField.getText(),
                        phoneField.getText(),
                        emailField.getText(),
                        addressField.getText(),
                        contactField.getText(),
                        null,
                        null
                );
            }
            return null;
        });

        return dialog;
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showWarning(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Предупреждение");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}