package ru.kafpin10.lab_6kursovic.service.impl;

import ru.kafpin10.lab_6kursovic.model.Order;
import ru.kafpin10.lab_6kursovic.dao.OrderDAO;
import ru.kafpin10.lab_6kursovic.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class OrderServiceImpl implements OrderService {

    private final OrderDAO orderDAO;

    public OrderServiceImpl(OrderDAO orderDAO) {
        this.orderDAO = orderDAO;
    }

    @Override
    public Order createOrder(Order order) {
        if (order.getOrderDate() == null) order.setOrderDate(LocalDate.now());
        if (order.getDeadlineDate() == null) throw new IllegalArgumentException("Дедлайн обязателен");
        if (order.getDeadlineDate().isBefore(order.getOrderDate())) throw new IllegalArgumentException("Дедлайн не может быть раньше даты заказа");
        BigDecimal totalCost = calculateTotalCost(order);
        order.setTotalCost(totalCost);
        return orderDAO.create(order);
    }

    @Override
    public Order updateOrder(Order order) {
        return orderDAO.update(order) ? order : null;
    }

    @Override
    public void cancelOrder(Long orderId) {
        orderDAO.delete(orderId);
    }

    @Override
    public void changeStatus(Long orderId, String newStatus) {
        orderDAO.changeStatus(orderId, newStatus, null);
    }

    @Override
    public Order findOrderById(Long id) {
        return orderDAO.findById(id).orElse(null);
    }

    @Override
    public List<Order> getAllOrders() {
        return orderDAO.findAll();
    }

    @Override
    public List<Order> getOrdersByClient(Long clientId) {
        return orderDAO.findByClient(clientId);
    }

    @Override
    public List<Order> getOrdersByStatus(String status) {
        return orderDAO.findByStatus(status);
    }

    @Override
    public List<Order> getOrdersByAuthor(Long authorId) {
        return orderDAO.findByAuthor(authorId);
    }

    @Override
    public List<Order> getAvailableOrdersForAuthor() {
        return orderDAO.findAvailableForAuthor();
    }

    @Override
    public BigDecimal calculateTotalCost(Order order) {
        BigDecimal baseTotal = order.getUnitPriceSnap()
                .multiply(BigDecimal.valueOf(order.getPageCount()))
                .multiply(BigDecimal.valueOf(order.getCirculation()));
        BigDecimal paperTotal = order.getPaperPriceSnap()
                .multiply(BigDecimal.valueOf(order.getPageCount()))
                .multiply(BigDecimal.valueOf(order.getCirculation()));
        return baseTotal.add(paperTotal);
    }

    @Override
    public boolean payOrderByBalance(Long orderId, Long clientId) {
        return orderDAO.payOrder(orderId, clientId);
    }

    @Override
    public boolean assignAuthorToOrder(Long orderId, Long authorId) {
        return orderDAO.assignAuthorToOrder(orderId, authorId);
    }

    @Override
    public List<ru.kafpin10.lab_6kursovic.OrderAuthor> getOrderAuthors(Long orderId) {

        return List.of();
    }
}