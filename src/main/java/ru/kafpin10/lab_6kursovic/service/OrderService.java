package ru.kafpin10.lab_6kursovic.service;

import ru.kafpin10.lab_6kursovic.model.Order;
import ru.kafpin10.lab_6kursovic.OrderAuthor;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService {
    Order createOrder(Order order);
    Order updateOrder(Order order);
    void cancelOrder(Long orderId);
    void changeStatus(Long orderId, String newStatus);
    Order findOrderById(Long id);
    List<Order> getAllOrders();
    List<Order> getOrdersByClient(Long clientId);
    List<Order> getOrdersByStatus(String status);
    List<Order> getOrdersByAuthor(Long authorId);
    List<Order> getAvailableOrdersForAuthor();
    BigDecimal calculateTotalCost(Order order);

    // Новые методы для работы с оплатой и авторами
    boolean payOrderByBalance(Long orderId, Long clientId);
    boolean assignAuthorToOrder(Long orderId, Long authorId);
    List<OrderAuthor> getOrderAuthors(Long orderId);
}