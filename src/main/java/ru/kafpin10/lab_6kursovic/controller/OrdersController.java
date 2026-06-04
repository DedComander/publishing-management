package ru.kafpin10.lab_6kursovic.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.kafpin10.lab_6kursovic.MainApplication;
import ru.kafpin10.lab_6kursovic.model.Order;
import ru.kafpin10.lab_6kursovic.Session;
import ru.kafpin10.lab_6kursovic.model.User;
import ru.kafpin10.lab_6kursovic.impl.OrderDAOImpl;
import ru.kafpin10.lab_6kursovic.service.OrderService;
import ru.kafpin10.lab_6kursovic.service.PaymentService;
import ru.kafpin10.lab_6kursovic.service.impl.OrderServiceImpl;
import ru.kafpin10.lab_6kursovic.service.impl.PaymentServiceImpl;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;

public class OrdersController {

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> colOrderNumber;
    @FXML private TableColumn<Order, String> colTitle;
    @FXML private TableColumn<Order, String> colClient;
    @FXML private TableColumn<Order, String> colProductType;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, String> colTotalCost;
    @FXML private TableColumn<Order, String> colOrderDate;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button availableOrdersButton;
    @FXML private Button changeStatusButton;
    @FXML private Button payOrderButton;
    @FXML private Button newOrderButton;
    @FXML private Button cancelOrderButton;

    private OrderService orderService;
    private PaymentService paymentService;
    private ObservableList<Order> orderList;
    private User currentUser;

    @FXML
    public void initialize() {
        OrderDAOImpl orderDAO = new OrderDAOImpl();
        orderService = new OrderServiceImpl(orderDAO);
        paymentService = new PaymentServiceImpl();

        currentUser = Session.getCurrentUser();
        if (currentUser != null) {
            if ("CLIENT".equals(currentUser.getRole())) {
                changeStatusButton.setVisible(false);
                newOrderButton.setVisible(true);   // клиент может создавать
                payOrderButton.setVisible(true);
                cancelOrderButton.setVisible(true);
            } else if ("AUTHOR".equals(currentUser.getRole())) {
                changeStatusButton.setVisible(true);
                newOrderButton.setVisible(false);
                payOrderButton.setVisible(false);
                cancelOrderButton.setVisible(false); // автор не отменяет
            } else {
                // admin всё видит
                changeStatusButton.setVisible(true);
                newOrderButton.setVisible(true);
                payOrderButton.setVisible(true);
                cancelOrderButton.setVisible(true);
            }
        }

        colOrderNumber.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getOrderNumber()));
        colTitle.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTitle()));
        colClient.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getClientName()));
        colProductType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getProductTypeName()));
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getOrderStatus()));
        colTotalCost.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTotalCost().toString()));
        colOrderDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getOrderDate().toString()));

        statusFilter.setItems(FXCollections.observableArrayList("NEW", "IN_PROGRESS", "PRINTING", "READY", "DELIVERED", "CANCELLED", "PAID"));


        if (currentUser != null && "AUTHOR".equals(currentUser.getRole())) {
            if (availableOrdersButton != null) {
                availableOrdersButton.setVisible(true);
            }
        }

        loadOrdersByRole();
    }

    private void loadOrdersByRole() {
        if (currentUser == null) {
            loadOrders();
            return;
        }
        String role = currentUser.getRole();
        switch (role) {
            case "CLIENT":
                orderList = FXCollections.observableArrayList(orderService.getOrdersByClient(currentUser.getRelatedId()));
                break;
            case "AUTHOR":
                orderList = FXCollections.observableArrayList(orderService.getOrdersByAuthor(currentUser.getRelatedId()));
                break;
            default:
                orderList = FXCollections.observableArrayList(orderService.getAllOrders());
                break;
        }
        ordersTable.setItems(orderList);
    }

    private void loadOrders() {
        orderList = FXCollections.observableArrayList(orderService.getAllOrders());
        ordersTable.setItems(orderList);
    }

    @FXML
    private void handleFilterByStatus() {
        String status = statusFilter.getValue();
        if (status != null && !status.isEmpty()) {
            orderList.setAll(orderService.getOrdersByStatus(status));
        } else {
            loadOrdersByRole();
        }
    }

    @FXML
    private void handleNewOrder() {
        if (currentUser != null && "AUTHOR".equals(currentUser.getRole())) {
            showAlert("Доступ запрещён", "Автор не может создавать заказы");
            return;
        }
        try {
            URL url = MainApplication.class.getResource("/ru/kafpin10/lab_6kursovic/order_form.fxml");
            if (url == null) {
                showAlert("Ошибка", "Файл order_form.fxml не найден в ресурсах. Проверьте сборку.");
                return;
            }
            FXMLLoader loader = new FXMLLoader(url);
            Stage stage = new Stage();
            stage.setTitle("Новый заказ - Издательство");
            Scene scene = new Scene(loader.load());

            URL cssUrl = MainApplication.class.getResource("/ru/kafpin10/lab_6kursovic/styles.css");
            if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());

            stage.setScene(scene);
            stage.setMinWidth(650);
            stage.setMinHeight(600);
            stage.showAndWait();
            loadOrdersByRole();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму создания заказа: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadOrdersByRole();
    }

    @FXML
    private void handleChangeStatus() {
        // Клиент не может менять статус
        if (currentUser != null && "CLIENT".equals(currentUser.getRole())) {
            showAlert("Доступ запрещён", "Клиент не может изменять статус заказа");
            return;
        }

        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }

        // Автор может менять статус только после оплаты
        if (currentUser != null && "AUTHOR".equals(currentUser.getRole())) {
            if (!"PAID".equals(selected.getOrderStatus())) {
                showAlert("Доступ запрещён", "Автор может изменять статус только после оплаты заказа");
                return;
            }
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(selected.getOrderStatus(),
                "NEW", "IN_PROGRESS", "PRINTING", "READY", "DELIVERED", "CANCELLED", "PAID");
        dialog.setTitle("Смена статуса");
        dialog.setHeaderText("Выберите новый статус для заказа " + selected.getOrderNumber());
        dialog.showAndWait().ifPresent(newStatus -> {
            orderService.changeStatus(selected.getOrderId(), newStatus);
            loadOrdersByRole();
        });
    }

    @FXML
    private void handlePayOrder() {
        if (currentUser == null || !"CLIENT".equals(currentUser.getRole())) {
            showAlert("Доступ запрещён", "Только клиент может оплатить заказ");
            return;
        }

        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ для оплаты");
            return;
        }

        if (!selected.getClientId().equals(currentUser.getRelatedId())) {
            showAlert("Ошибка", "Вы можете оплатить только свой заказ");
            return;
        }

        if (!"NEW".equals(selected.getOrderStatus())) {
            showAlert("Ошибка", "Можно оплатить только заказ в статусе NEW");
            return;
        }

        BigDecimal balance = paymentService.getClientBalance(currentUser.getRelatedId());

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Оплата заказа");
        confirm.setHeaderText("Подтверждение оплаты");
        confirm.setContentText(String.format(
                "Заказ №%s\nНазвание: %s\nСумма: %.2f ₽\nВаш баланс: %.2f ₽\n\nОплатить?",
                selected.getOrderNumber(), selected.getTitle(), selected.getTotalCost(), balance
        ));

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = orderService.payOrderByBalance(selected.getOrderId(), currentUser.getRelatedId());
                if (success) {
                    showAlert("Успех", "Заказ оплачен! Статус изменён на PAID");
                    loadOrdersByRole();
                } else {
                    showAlert("Ошибка", "Недостаточно средств на балансе");
                }
            }
        });
    }

    @FXML
    private void handleViewDetails() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Детали заказа");
        alert.setHeaderText("Заказ №" + selected.getOrderNumber());
        alert.setContentText(
                "Название: " + selected.getTitle() + "\n" +
                        "Клиент: " + selected.getClientName() + "\n" +
                        "Тип продукции: " + selected.getProductTypeName() + "\n" +
                        "Тираж: " + selected.getCirculation() + "\n" +
                        "Страниц: " + selected.getPageCount() + "\n" +
                        "Формат: " + selected.getFormat() + "\n" +
                        "Цветность: " + selected.getColorType() + "\n" +
                        "Статус: " + selected.getOrderStatus() + "\n" +
                        "Дата заказа: " + selected.getOrderDate() + "\n" +
                        "Дедлайн: " + selected.getDeadlineDate() + "\n" +
                        "Стоимость: " + selected.getTotalCost()
        );
        alert.showAndWait();
    }

    @FXML
    private void handleCancelOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }

        // Клиент может отменить только свой заказ в статусе NEW
        if (currentUser != null && "CLIENT".equals(currentUser.getRole())) {
            if (!selected.getClientId().equals(currentUser.getRelatedId())) {
                showAlert("Ошибка", "Вы можете отменить только свой заказ");
                return;
            }
            if (!"NEW".equals(selected.getOrderStatus())) {
                showAlert("Ошибка", "Можно отменить только заказ в статусе NEW");
                return;
            }
            orderService.cancelOrder(selected.getOrderId());
            loadOrdersByRole();
            return;
        }

        // Автор не может отменять заказы
        if (currentUser != null && "AUTHOR".equals(currentUser.getRole())) {
            showAlert("Доступ запрещён", "Автор не может отменять заказы");
            return;
        }

        // Для админа - подтверждение
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Отменить заказ?");
        confirm.setContentText("Вы уверены, что хотите отменить заказ №" + selected.getOrderNumber());
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                orderService.cancelOrder(selected.getOrderId());
                loadOrdersByRole();
            }
        });
    }

    @FXML
    private void handleAvailableOrders() {
        if (currentUser == null || !"AUTHOR".equals(currentUser.getRole())) {
            showAlert("Доступ запрещён", "Только для авторов");
            return;
        }

        try {
            URL url = MainApplication.class.getResource("/ru/kafpin10/lab_6kursovic/available_orders_view.fxml");
            if (url == null) {
                showAlert("Ошибка", "Файл available_orders_view.fxml не найден в ресурсах. Проверьте сборку.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Stage stage = new Stage();
            stage.setTitle("Доступные заказы");

            Scene scene = new Scene(loader.load());
            URL cssUrl = MainApplication.class.getResource("/ru/kafpin10/lab_6kursovic/styles.css");
            if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());

            stage.setScene(scene);
            stage.setMinWidth(800);
            stage.setMinHeight(500);
            stage.showAndWait();

            loadOrdersByRole();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть список доступных заказов: " + e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}