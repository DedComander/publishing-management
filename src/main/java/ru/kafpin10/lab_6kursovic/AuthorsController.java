package ru.kafpin10.lab_6kursovic;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ru.kafpin10.lab_6kursovic.impl.AuthorDAOImpl;

public class AuthorsController {

    @FXML private TableView<Author> authorsTable;
    @FXML private TableColumn<Author, Long> colId;
    @FXML private TableColumn<Author, String> colFullName;
    @FXML private TableColumn<Author, String> colBirthDate;
    @FXML private TableColumn<Author, String> colEmail;
    @FXML private TableColumn<Author, String> colPhone;
    @FXML private TextField searchField;

    private AuthorDAOImpl authorDAO;
    private ObservableList<Author> authorList;

    @FXML
    public void initialize() {
        authorDAO = new AuthorDAOImpl();

        colId.setCellValueFactory(new PropertyValueFactory<>("authorId"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colBirthDate.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getBirthDate() != null ?
                        cellData.getValue().getBirthDate().toString() : ""));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        loadAuthors();
    }

    private void loadAuthors() {
        authorList = FXCollections.observableArrayList(authorDAO.findAll());
        authorsTable.setItems(authorList);
    }

    @FXML
    private void handleSearch() {
        String text = searchField.getText().toLowerCase();
        if (text.isEmpty()) {
            loadAuthors();
            return;
        }
        ObservableList<Author> filtered = FXCollections.observableArrayList();
        for (Author a : authorDAO.findAll()) {
            if (a.getFullName().toLowerCase().contains(text) ||
                    (a.getEmail() != null && a.getEmail().toLowerCase().contains(text))) {
                filtered.add(a);
            }
        }
        authorsTable.setItems(filtered);
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadAuthors();
    }

    @FXML
    private void handleRefresh() {
        loadAuthors();
    }

    @FXML
    private void handleAddAuthor() {
        showInfo("Добавление автора будет реализовано позже");
    }

    @FXML
    private void handleEditAuthor() {
        Author selected = authorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите автора для редактирования");
            return;
        }
        showInfo("Редактирование автора: " + selected.getFullName());
    }

    @FXML
    private void handleDeleteAuthor() {
        Author selected = authorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите автора для удаления");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Удаление автора");
        confirm.setHeaderText("Удалить автора?");
        confirm.setContentText("Вы уверены, что хотите удалить " + selected.getFullName());
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean deleted = authorDAO.delete(selected.getAuthorId());
                if (deleted) {
                    loadAuthors();
                    showInfo("Автор удалён");
                } else {
                    showError("Не удалось удалить автора");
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