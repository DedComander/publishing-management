package ru.kafpin10.lab_6kursovic.dao;

import ru.kafpin10.lab_6kursovic.model.Order;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OrderDAO {

    Order create(Order order);
    Optional<Order> findById(Long id);
    List<Order> findAll();
    boolean update(Order order);
    boolean delete(Long id);

    // Фильтры
    List<Order> findByStatus(String status);
    List<Order> findByClient(Long clientId);
    List<Order> findByDateRange(LocalDate startDate, LocalDate endDate);
    List<Order> findByAuthor(Long authorId);

    // Бизнес-операции
    boolean payOrder(Long orderId, Long clientId);
    boolean changeStatus(Long orderId, String newStatus, Long userId);
    boolean assignAuthorToOrder(Long orderId, Long authorId);
    List<Order> findAvailableForAuthor();
}