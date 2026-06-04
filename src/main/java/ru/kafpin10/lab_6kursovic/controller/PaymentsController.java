package ru.kafpin10.lab_6kursovic.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ru.kafpin10.lab_6kursovic.model.Payment;
import ru.kafpin10.lab_6kursovic.dao.PaymentDAO;
import ru.kafpin10.lab_6kursovic.impl.PaymentDAOImpl;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;

public class PaymentsController {

    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, Long> colPaymentId;
    @FXML private TableColumn<Payment, String> colOrderNumber;
    @FXML private TableColumn<Payment, String> colAmount;
    @FXML private TableColumn<Payment, String> colPaymentDate;
    @FXML private TableColumn<Payment, String> colPaymentType;
    @FXML private TableColumn<Payment, String> colPaymentStatus;
    @FXML private TableColumn<Payment, String> colTransactionRef;

    @FXML private DatePicker startDate;
    @FXML private DatePicker endDate;

    private PaymentDAO paymentDAO;
    private ObservableList<Payment> paymentList;

    @FXML
    public void initialize() {
        paymentDAO = new PaymentDAOImpl();

        colOrderNumber.setCellValueFactory(cellData ->
                new SimpleStringProperty(getOrderNumber(cellData.getValue().getOrderId())));
        colAmount.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getAmount().toString()));
        colPaymentDate.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPaymentDate().toString()));
        colPaymentType.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPaymentType()));
        colPaymentStatus.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPaymentStatus()));
        colTransactionRef.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTransactionRef() != null ?
                        cellData.getValue().getTransactionRef() : ""));

        loadPayments();
    }

    private String getOrderNumber(Long orderId) {
        if (orderId == null) return "";
        // Используем DatabaseManager вместо DatabaseConnection
        String sql = "SELECT order_number FROM publishing.orders WHERE order_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, orderId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("order_number");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }

    private void loadPayments() {
        paymentList = FXCollections.observableArrayList(paymentDAO.findAll());
        paymentsTable.setItems(paymentList);
    }

    @FXML
    private void handleFilterByDate() {
        LocalDate start = startDate.getValue();
        LocalDate end = endDate.getValue();
        if (start == null || end == null) {
            showWarning("Выберите обе даты для фильтрации");
            return;
        }
        paymentList.setAll(paymentDAO.findByDateRange(start, end));
    }

    @FXML
    private void handleResetFilter() {
        startDate.setValue(null);
        endDate.setValue(null);
        loadPayments();
    }

    @FXML
    private void handleRefresh() {
        loadPayments();
    }

    @FXML
    private void handleAddPayment() {
        showInfo("Регистрация платежа выполняется автоматически при оплате заказа");
    }

    @FXML
    private void handleViewDetails() {
        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите платеж для просмотра деталей");
            return;
        }
        showInfo("Платеж ID: " + selected.getPaymentId() +
                "\nСумма: " + selected.getAmount() +
                "\nСтатус: " + selected.getPaymentStatus());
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
}