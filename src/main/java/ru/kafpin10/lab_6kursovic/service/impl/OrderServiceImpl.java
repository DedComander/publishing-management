package ru.kafpin10.lab_6kursovic.service.impl;

import ru.kafpin10.lab_6kursovic.*;
import ru.kafpin10.lab_6kursovic.service.OrderService;
import ru.kafpin10.lab_6kursovic.service.PaymentService;
import ru.kafpin10.lab_6kursovic.util.DatabaseConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OrderServiceImpl implements OrderService {

    private final OrderDAO orderDAO;

    public OrderServiceImpl(OrderDAO orderDAO) {
        this.orderDAO = orderDAO;
    }

    @Override
    public Order createOrder(Order order) {
        if (order.getDeadlineDate().isBefore(order.getOrderDate())) {
            throw new IllegalArgumentException("Дедлайн не может быть раньше даты заказа");
        }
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
        Order order = orderDAO.findById(orderId).orElse(null);
        if (order != null) {
            if ("DELIVERED".equals(order.getOrderStatus())) {
                throw new IllegalStateException("Нельзя отменить доставленный заказ");
            }
            orderDAO.delete(orderId);
        }
    }

    @Override
    public void changeStatus(Long orderId, String newStatus) {
        Order order = orderDAO.findById(orderId).orElse(null);
        if (order != null) {
            String currentStatus = order.getOrderStatus();
            if ("CANCELLED".equals(currentStatus) || "DELIVERED".equals(currentStatus)) {
                throw new IllegalStateException("Нельзя изменить статус отменённого или доставленного заказа");
            }
            order.setOrderStatus(newStatus);
            if ("DELIVERED".equals(newStatus)) {
                order.setCompletionDate(LocalDate.now());
            }
            orderDAO.update(order);
        }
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
        // ✅ НОВАЯ РЕАЛИЗАЦИЯ
        List<Order> allOrders = orderDAO.findAll();
        return allOrders.stream()
                .filter(order -> "NEW".equals(order.getOrderStatus()))
                .filter(order -> getOrderAuthors(order.getOrderId()).isEmpty())
                .collect(Collectors.toList());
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
        Order order = orderDAO.findById(orderId).orElse(null);
        if (order == null) return false;
        if (!"NEW".equals(order.getOrderStatus()) && !"IN_PROGRESS".equals(order.getOrderStatus())) {
            return false;
        }

        PaymentService paymentService = new PaymentServiceImpl();
        BigDecimal clientBalance = paymentService.getClientBalance(clientId);

        if (clientBalance.compareTo(order.getTotalCost()) >= 0) {
            boolean paid = paymentService.processClientPayment(clientId, order.getTotalCost());
            if (paid) {
                order.setOrderStatus("PAID");
                orderDAO.update(order);

                // Начисляем авторам 10% от суммы
                List<OrderAuthor> authors = getOrderAuthors(orderId);
                if (!authors.isEmpty()) {
                    BigDecimal authorShare = order.getTotalCost().multiply(BigDecimal.valueOf(0.1));
                    BigDecimal sharePerAuthor = authorShare.divide(BigDecimal.valueOf(authors.size()), 2, RoundingMode.HALF_UP);
                    for (OrderAuthor author : authors) {
                        paymentService.addAuthorEarning(orderId, author.getAuthorId(), sharePerAuthor);
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean assignAuthorToOrder(Long orderId, Long authorId) {
        // Проверяем, не привязан ли уже автор
        List<Order> authorOrders = orderDAO.findByAuthor(authorId);
        for (Order o : authorOrders) {
            if (o.getOrderId().equals(orderId)) {
                return false;
            }
        }

        String sql = "INSERT INTO publishing.order_authors (order_id, author_id, author_role, royalty_percent) VALUES (?, ?, 'AUTHOR', 10.0)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, orderId);
            stmt.setLong(2, authorId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<OrderAuthor> getOrderAuthors(Long orderId) {
        List<OrderAuthor> authors = new ArrayList<>();
        String sql = "SELECT * FROM publishing.order_authors WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, orderId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                authors.add(new OrderAuthor(
                        rs.getLong("order_author_id"),
                        rs.getLong("order_id"),
                        rs.getLong("author_id"),
                        rs.getString("author_role"),
                        rs.getBigDecimal("royalty_percent")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return authors;
    }
}