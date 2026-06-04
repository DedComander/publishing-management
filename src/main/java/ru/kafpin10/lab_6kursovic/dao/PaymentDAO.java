package ru.kafpin10.lab_6kursovic.dao;

import ru.kafpin10.lab_6kursovic.model.Payment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PaymentDAO {
    Payment create(Payment payment);
    Optional<Payment> findById(Long id);
    List<Payment> findAll();
    List<Payment> findByOrder(Long orderId);
    List<Payment> findByDateRange(LocalDate start, LocalDate end);
    boolean update(Payment payment);
    boolean delete(Long id);
}