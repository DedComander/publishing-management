package ru.kafpin10.lab_6kursovic;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ru.kafpin10.lab_6kursovic.impl.OrderDAOImpl;
import ru.kafpin10.lab_6kursovic.service.OrderService;
import ru.kafpin10.lab_6kursovic.service.impl.OrderServiceImpl;

import java.util.List;
import java.util.stream.Collectors;

public class AvailableOrdersController {

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> colOrderNumber;
    @FXML private TableColumn<Order, String> colTitle;
    @FXML private TableColumn<Order, String> colClient;
    @FXML private TableColumn<Order, String> colProductType;
    @FXML private TableColumn<Order, String> colTotalCost;

    private OrderService orderService;
    private ObservableList<Order> orderList;

    @FXML
    public void initialize() {
        orderService = new OrderServiceImpl(new OrderDAOImpl());

        colOrderNumber.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getOrderNumber()));
        colTitle.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTitle()));
        colClient.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getClientName()));
        colProductType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getProductTypeName()));
        colTotalCost.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTotalCost().toString()));

        loadAvailableOrders();
    }

    private void loadAvailableOrders() {
        List<Order> allOrders = orderService.getAllOrders();
        // Фильтруем заказы: только NEW и без авторов
        List<Order> available = allOrders.stream()
                .filter(o -> "NEW".equals(o.getOrderStatus()))
                .filter(o -> orderService.getOrderAuthors(o.getOrderId()).isEmpty())
                .collect(Collectors.toList());

        orderList = FXCollections.observableArrayList(available);
        ordersTable.setItems(orderList);
    }

    @FXML
    private void handleTakeOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заказ");
            return;
        }

        User currentUser = Session.getCurrentUser();
        if (currentUser == null || !"AUTHOR".equals(currentUser.getRole())) {
            showAlert("Ошибка", "Только автор может взять заказ");
            return;
        }

        boolean success = orderService.assignAuthorToOrder(selected.getOrderId(), currentUser.getRelatedId());
        if (success) {
            showAlert("Успех", "Заказ назначен на вас!");
            loadAvailableOrders();
        } else {
            showAlert("Ошибка", "Не удалось назначить заказ");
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