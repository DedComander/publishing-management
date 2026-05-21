package ru.kafpin10.lab_6kursovic;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ru.kafpin10.lab_6kursovic.impl.ClientDAOImpl;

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
        // Вызов диалога добавления клиента (можно реализовать отдельно)
        showInfo("Функция добавления клиента будет реализована позже");
    }

    @FXML
    private void handleEditClient() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите клиента для редактирования");
            return;
        }
        showInfo("Редактирование клиента: " + selected.getFullName());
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