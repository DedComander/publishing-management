package ru.kafpin10.lab_6kursovic;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ru.kafpin10.lab_6kursovic.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

public class OrderFormController {

    // Новое поле для названия издания
    @FXML private TextField titleField;

    @FXML private ComboBox<Client> clientCombo;
    @FXML private ComboBox<ProductType> productTypeCombo;
    @FXML private ComboBox<PaperType> paperTypeCombo;
    @FXML private ComboBox<String> formatCombo;
    @FXML private ComboBox<String> colorTypeCombo;
    @FXML private TextField pageCountField;
    @FXML private TextField circulationField;
    @FXML private DatePicker deadlineDatePicker;
    @FXML private TextArea notesArea;
    @FXML private Label totalCostLabel;

    private BigDecimal currentUnitPrice = BigDecimal.ZERO;
    private BigDecimal currentPaperPrice = BigDecimal.ZERO;

    @FXML
    public void initialize() {
        // Настройка комбобоксов
        formatCombo.setItems(FXCollections.observableArrayList("A3", "A4", "A5", "B5", "A6"));
        colorTypeCombo.setItems(FXCollections.observableArrayList("BLACK_WHITE", "COLOR"));
        colorTypeCombo.setValue("BLACK_WHITE");
        deadlineDatePicker.setValue(LocalDate.now().plusDays(30));

        // Загрузка данных
        loadClients();
        loadProductTypes();
        loadPaperTypes();

        // Слушатели для пересчёта стоимости
        pageCountField.textProperty().addListener((obs, old, val) -> calculateTotalCost());
        circulationField.textProperty().addListener((obs, old, val) -> calculateTotalCost());

        productTypeCombo.valueProperty().addListener((obs, old, val) -> {
            if (val != null) {
                currentUnitPrice = val.getBasePrice();
                calculateTotalCost();
            }
        });
        paperTypeCombo.valueProperty().addListener((obs, old, val) -> {
            if (val != null) {
                currentPaperPrice = val.getPricePerSheet();
                calculateTotalCost();
            }
        });
    }

    private void loadClients() {
        String sql = "SELECT client_id, full_name, company_name FROM publishing.clients WHERE is_deleted = false";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String name = rs.getString("full_name");
                if (name == null || name.trim().isEmpty()) {
                    name = rs.getString("company_name");
                }
                Client client = new Client(
                        rs.getLong("client_id"), null, name, null, null, null, null, null, null, null, null
                );
                clientCombo.getItems().add(client);
            }
            if (!clientCombo.getItems().isEmpty()) {
                clientCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Ошибка загрузки клиентов: " + e.getMessage());
        }
    }

    private void loadProductTypes() {
        String sql = "SELECT product_type_id, type_name, base_price FROM publishing.product_types WHERE is_active = true";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ProductType pt = new ProductType(
                        rs.getInt("product_type_id"),
                        rs.getString("type_name"),
                        null,
                        rs.getBigDecimal("base_price"),
                        true
                );
                productTypeCombo.getItems().add(pt);
            }
            if (!productTypeCombo.getItems().isEmpty()) {
                productTypeCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Ошибка загрузки типов продукции: " + e.getMessage());
        }
    }

    private void loadPaperTypes() {
        String sql = "SELECT paper_type_id, paper_name, price_per_sheet FROM publishing.paper_types WHERE is_active = true";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                PaperType pt = new PaperType(
                        rs.getInt("paper_type_id"),
                        rs.getString("paper_name"),
                        null,
                        rs.getBigDecimal("price_per_sheet"),
                        true
                );
                paperTypeCombo.getItems().add(pt);
            }
            if (!paperTypeCombo.getItems().isEmpty()) {
                paperTypeCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Ошибка загрузки типов бумаги: " + e.getMessage());
        }
    }

    private void calculateTotalCost() {
        try {
            if (pageCountField.getText() == null || pageCountField.getText().trim().isEmpty() ||
                    circulationField.getText() == null || circulationField.getText().trim().isEmpty()) {
                totalCostLabel.setText("0.00 ₽");
                return;
            }
            int pageCount = Integer.parseInt(pageCountField.getText().trim());
            int circulation = Integer.parseInt(circulationField.getText().trim());
            if (pageCount <= 0 || circulation <= 0) {
                totalCostLabel.setText("0.00 ₽");
                return;
            }
            BigDecimal costPerCopy = currentUnitPrice.add(currentPaperPrice).multiply(BigDecimal.valueOf(pageCount));
            BigDecimal total = costPerCopy.multiply(BigDecimal.valueOf(circulation));
            totalCostLabel.setText(String.format("%,.2f ₽", total));
        } catch (NumberFormatException e) {
            totalCostLabel.setText("0.00 ₽");
        }
    }

    @FXML
    private void handleCalculate() {
        calculateTotalCost();
        if (!pageCountField.getText().isEmpty() && !circulationField.getText().isEmpty()) {
            showInfo("Стоимость рассчитана!");
        } else {
            showError("Заполните количество страниц и тираж");
        }
    }

    @FXML
    private void handleSave() {
        // Валидация
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showError("Введите название издания!");
            return;
        }
        if (clientCombo.getValue() == null) {
            showError("Выберите клиента!");
            return;
        }
        if (productTypeCombo.getValue() == null) {
            showError("Выберите тип продукции!");
            return;
        }
        if (paperTypeCombo.getValue() == null) {
            showError("Выберите тип бумаги!");
            return;
        }
        if (formatCombo.getValue() == null) {
            showError("Выберите формат!");
            return;
        }
        if (pageCountField.getText().trim().isEmpty()) {
            showError("Введите количество страниц!");
            return;
        }
        if (circulationField.getText().trim().isEmpty()) {
            showError("Введите тираж!");
            return;
        }
        if (deadlineDatePicker.getValue() == null) {
            showError("Выберите дату дедлайна!");
            return;
        }

        try {
            int pageCount = Integer.parseInt(pageCountField.getText().trim());
            int circulation = Integer.parseInt(circulationField.getText().trim());
            LocalDate deadline = deadlineDatePicker.getValue();
            String format = formatCombo.getValue();
            String colorType = colorTypeCombo.getValue();
            String notes = notesArea.getText();

            // Расчёт стоимости
            BigDecimal costPerCopy = currentUnitPrice.add(currentPaperPrice).multiply(BigDecimal.valueOf(pageCount));
            BigDecimal totalCost = costPerCopy.multiply(BigDecimal.valueOf(circulation));

            Connection conn = DatabaseConnection.getConnection();

            // Генерация номера заказа
            String generateNumberSQL = """
                SELECT 'ORD-' || TO_CHAR(CURRENT_DATE, 'YYYY') || '-' || 
                       (COALESCE((SELECT MAX(CAST(SUBSTRING(order_number FROM '-([0-9]+)$') AS INTEGER)) 
                                 FROM publishing.orders), 0) + 1)::TEXT
                """;
            String orderNumber;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(generateNumberSQL)) {
                rs.next();
                orderNumber = rs.getString(1);
            }

            // Вставка заказа (ДОБАВЛЕНО ПОЛЕ title)
            String insertSQL = """
                INSERT INTO publishing.orders (
                    order_number, title, client_id, product_type_id, paper_type_id,
                    format, page_count, circulation, color_type,
                    unit_price_snap, paper_price_snap, total_cost,
                    order_status, order_date, deadline_date, notes, created_by
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                pstmt.setString(1, orderNumber);
                pstmt.setString(2, title);
                pstmt.setLong(3, clientCombo.getValue().getClientId());
                pstmt.setInt(4, productTypeCombo.getValue().getProductTypeId());
                pstmt.setInt(5, paperTypeCombo.getValue().getPaperTypeId());
                pstmt.setString(6, format);
                pstmt.setInt(7, pageCount);
                pstmt.setInt(8, circulation);
                pstmt.setString(9, colorType);
                pstmt.setBigDecimal(10, currentUnitPrice);
                pstmt.setBigDecimal(11, currentPaperPrice);
                pstmt.setBigDecimal(12, totalCost);
                pstmt.setString(13, "NEW");
                pstmt.setDate(14, Date.valueOf(LocalDate.now()));
                pstmt.setDate(15, Date.valueOf(deadline));
                pstmt.setString(16, notes.isEmpty() ? null : notes);
                pstmt.setString(17, "SYSTEM");

                pstmt.executeUpdate();
            }

            showSuccess("Заказ №" + orderNumber + " успешно создан!\n" +
                    "Название: " + title + "\n" +
                    "Сумма: " + String.format("%,.2f", totalCost) + " ₽");
            handleCancel();

        } catch (NumberFormatException e) {
            showError("Проверьте правильность ввода чисел (страницы и тираж должны быть целыми числами)!");
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Ошибка базы данных: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        clientCombo.getScene().getWindow().hide();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showSuccess(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Успех");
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