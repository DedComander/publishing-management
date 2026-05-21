package ru.kafpin10.lab_6kursovic;

import java.util.List;
import java.util.Optional;

public interface OrderDAO {
    Order create(Order order);
    Optional<Order> findById(Long id);
    List<Order> findAll();
    boolean update(Order order);
    boolean delete(Long id);
    List<Order> findByStatus(String status);
    List<Order> findByClient(Long clientId);
    List<Order> findByDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate);
    List<Order> findByAuthor(Long authorId);
}