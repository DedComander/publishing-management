package ru.kafpin10.lab_6kursovic.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import ru.kafpin10.lab_6kursovic.model.Author;
import ru.kafpin10.lab_6kursovic.impl.AuthorDAOImpl;

import java.time.LocalDate;
import java.util.Optional;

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
        // Диалог добавления
        Dialog<Author> dialog = createAuthorDialog(null);
        Optional<Author> result = dialog.showAndWait();
        result.ifPresent(author -> {
            Author created = authorDAO.create(author);
            if (created != null) {
                loadAuthors();
                showInfo("Автор добавлен");
            } else {
                showError("Не удалось добавить автора");
            }
        });
    }

    @FXML
    private void handleEditAuthor() {
        Author selected = authorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите автора для редактирования");
            return;
        }

        Dialog<Author> dialog = createAuthorDialog(selected);
        Optional<Author> result = dialog.showAndWait();
        result.ifPresent(author -> {
            boolean updated = authorDAO.update(author);
            if (updated) {
                loadAuthors();
                showInfo("Автор обновлён");
            } else {
                showError("Не удалось обновить автора");
            }
        });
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

    private Dialog<Author> createAuthorDialog(Author existing) {
        Dialog<Author> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Добавление автора" : "Редактирование автора");

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("ФИО");
        DatePicker birthDatePicker = new DatePicker();
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Телефон");
        TextArea biographyArea = new TextArea();
        biographyArea.setPromptText("Биография");
        biographyArea.setPrefRowCount(3);

        if (existing != null) {
            fullNameField.setText(existing.getFullName());
            birthDatePicker.setValue(existing.getBirthDate());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone());
            biographyArea.setText(existing.getBiography());
        }

        grid.add(new Label("ФИО:"), 0, 0);
        grid.add(fullNameField, 1, 0);
        grid.add(new Label("Дата рождения:"), 0, 1);
        grid.add(birthDatePicker, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Телефон:"), 0, 3);
        grid.add(phoneField, 1, 3);
        grid.add(new Label("Биография:"), 0, 4);
        grid.add(biographyArea, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return new Author(
                        existing != null ? existing.getAuthorId() : null,
                        fullNameField.getText(),
                        birthDatePicker.getValue(),
                        emailField.getText(),
                        phoneField.getText(),
                        biographyArea.getText(),
                        null,
                        null,
                        false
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