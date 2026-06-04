package ru.kafpin10.lab_6kursovic.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.kafpin10.lab_6kursovic.Session;
import ru.kafpin10.lab_6kursovic.model.*;
import ru.kafpin10.lab_6kursovic.service.OrderService;
import ru.kafpin10.lab_6kursovic.service.impl.OrderServiceImpl;
import ru.kafpin10.lab_6kursovic.dao.OrderDAO;
import ru.kafpin10.lab_6kursovic.impl.OrderDAOImpl;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

public class OrderFormController {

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
    @FXML private Label clientLabel;

    private BigDecimal currentUnitPrice = BigDecimal.ZERO;
    private BigDecimal currentPaperPrice = BigDecimal.ZERO;
    private OrderService orderService;

    @FXML
    public void initialize() {
        orderService = new OrderServiceImpl(new OrderDAOImpl());

        formatCombo.setItems(FXCollections.observableArrayList("A3", "A4", "A5", "B5", "A6"));
        colorTypeCombo.setItems(FXCollections.observableArrayList("BLACK_WHITE", "COLOR"));
        colorTypeCombo.setValue("BLACK_WHITE");
        deadlineDatePicker.setValue(LocalDate.now().plusDays(30));

        loadClients();
        loadProductTypes();
        loadPaperTypes();

        pageCountField.textProperty().addListener((obs, old, val) -> calculatePreview());
        circulationField.textProperty().addListener((obs, old, val) -> calculatePreview());
        productTypeCombo.valueProperty().addListener((obs, old, val) -> {
            if (val != null) { currentUnitPrice = val.getBasePrice(); calculatePreview(); }
        });
        paperTypeCombo.valueProperty().addListener((obs, old, val) -> {
            if (val != null) { currentPaperPrice = val.getPricePerSheet(); calculatePreview(); }
        });

        // === НОВОЕ: автоматический выбор клиента для авторизованного пользователя ===
        preselectCurrentClient();
    }

    private void preselectCurrentClient() {
        User currentUser = Session.getCurrentUser();
        if (currentUser == null) return;

        // Для администратора оставляем выбор клиента видимым
        if ("ADMIN".equals(currentUser.getRole())) {
            clientCombo.setVisible(true);
            clientCombo.setManaged(true);
            clientLabel.setVisible(true);
            clientLabel.setManaged(true);
            return;
        }

        // Для клиента или автора – скрываем поле и подставляем текущего клиента/автора
        Long relatedId = currentUser.getRelatedId();
        String role = currentUser.getRole();

        if ("CLIENT".equals(role)) {
            for (Client client : clientCombo.getItems()) {
                if (client.getClientId().equals(relatedId)) {
                    clientCombo.getSelectionModel().select(client);
                    break;
                }
            }
        } else if ("AUTHOR".equals(role)) {
            // Для автора можно либо скрыть поле, либо использовать автора как клиента?
            // По логике автор не создаёт заказы, но если разрешено – скрываем.
            // Можно также установить заглушку, но автору создавать заказы не нужно (у вас уже запрещено в handleNewOrder).
        }

        // Скрываем элемент и метку
        clientCombo.setVisible(false);
        clientCombo.setManaged(false);
        clientLabel.setVisible(false);
        clientLabel.setManaged(false);
    }

    private void loadClients() {
        String sql = "SELECT client_id, full_name, company_name FROM publishing.clients WHERE is_deleted = false";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String name = rs.getString("full_name");
                if (name == null || name.trim().isEmpty()) name = rs.getString("company_name");
                Client client = new Client(rs.getLong("client_id"), null, name, null, null, null, null, null, null, null, null);
                clientCombo.getItems().add(client);
            }
            if (!clientCombo.getItems().isEmpty()) clientCombo.getSelectionModel().selectFirst();
        } catch (SQLException e) {
            showError("Ошибка загрузки клиентов: " + e.getMessage());
        }
    }

    private void loadProductTypes() {
        String sql = "SELECT product_type_id, type_name, base_price FROM publishing.product_types WHERE is_active = true";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ProductType pt = new ProductType(rs.getInt("product_type_id"), rs.getString("type_name"), null, rs.getBigDecimal("base_price"), true);
                productTypeCombo.getItems().add(pt);
            }
            if (!productTypeCombo.getItems().isEmpty()) productTypeCombo.getSelectionModel().selectFirst();
        } catch (SQLException e) {
            showError("Ошибка загрузки типов продукции: " + e.getMessage());
        }
    }

    private void loadPaperTypes() {
        String sql = "SELECT paper_type_id, paper_name, price_per_sheet FROM publishing.paper_types WHERE is_active = true";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                PaperType pt = new PaperType(rs.getInt("paper_type_id"), rs.getString("paper_name"), null, rs.getBigDecimal("price_per_sheet"), true);
                paperTypeCombo.getItems().add(pt);
            }
            if (!paperTypeCombo.getItems().isEmpty()) paperTypeCombo.getSelectionModel().selectFirst();
        } catch (SQLException e) {
            showError("Ошибка загрузки типов бумаги: " + e.getMessage());
        }
    }

    private void calculatePreview() {
        try {
            if (pageCountField.getText().trim().isEmpty() || circulationField.getText().trim().isEmpty()) {
                totalCostLabel.setText("0.00 ₽");
                return;
            }
            int pages = Integer.parseInt(pageCountField.getText().trim());
            int circ = Integer.parseInt(circulationField.getText().trim());
            if (pages <= 0 || circ <= 0) { totalCostLabel.setText("0.00 ₽"); return; }

            BigDecimal perCopy = currentUnitPrice.add(currentPaperPrice).multiply(BigDecimal.valueOf(pages));
            BigDecimal total = perCopy.multiply(BigDecimal.valueOf(circ));
            totalCostLabel.setText(String.format("%,.2f ₽", total));
        } catch (NumberFormatException e) {
            totalCostLabel.setText("0.00 ₽");
        }
    }

    @FXML
    private void handleCalculate() {
        calculatePreview();
    }


    @FXML
    private void handleSave() {

        User currentUser = Session.getCurrentUser();
        if (currentUser == null) {
            showError("Пользователь не авторизован");
            return;
        }


        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showError("Введите название издания!");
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

            if (deadline.isBefore(LocalDate.now())) {
                showError("Дедлайн не может быть в прошлом!");
                return;
            }


            Long clientId;
            if ("ADMIN".equals(currentUser.getRole())) {
                // Администратор выбирает клиента из комбобокса
                if (clientCombo.getValue() == null) {
                    showError("Выберите клиента!");
                    return;
                }
                clientId = clientCombo.getValue().getClientId();
            } else {
                // Клиент или автор берём related_id из сессии
                clientId = currentUser.getRelatedId();
                if (clientId == null) {
                    showError("У вашей учётной записи не привязан клиент");
                    return;
                }
            }


            Order order = new Order();
            order.setTitle(title);
            order.setClientId(clientId);
            order.setProductTypeId((long) productTypeCombo.getValue().getProductTypeId());
            order.setPaperTypeId((long) paperTypeCombo.getValue().getPaperTypeId());
            order.setFormat(formatCombo.getValue());
            order.setPageCount(pageCount);
            order.setCirculation(circulation);
            order.setColorType(colorTypeCombo.getValue());
            order.setDeadlineDate(deadline);
            order.setNotes(notesArea.getText());
            order.setUnitPriceSnap(currentUnitPrice);
            order.setPaperPriceSnap(currentPaperPrice);
            order.setOrderDate(LocalDate.now());
            order.setCreatedBy(currentUser.getPhone());

            // 5. Вызываем сервис для создания заказа
            Order created = orderService.createOrder(order);

            if (created != null && created.getOrderId() != null) {
                showSuccess(String.format("Заказ №%s успешно создан!\nНазвание: %s\nСумма: %,.2f ₽",
                        created.getOrderNumber(), created.getTitle(), created.getTotalCost()));
                closeWindow();
            } else {
                showError("Не удалось создать заказ");
            }

        } catch (NumberFormatException e) {
            showError("Проверьте правильность ввода чисел (страницы и тираж должны быть целыми числами)!");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка при сохранении заказа: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) titleField.getScene().getWindow();
        if (stage != null) stage.close();
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showSuccess(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}