package ru.kafpin10.lab_6kursovic.service;

import java.math.BigDecimal;

public interface PaymentService {

    // Методы для клиентов
    boolean processClientPayment(Long clientId, BigDecimal amount);
    boolean addClientBalance(Long clientId, BigDecimal amount);
    BigDecimal getClientBalance(Long clientId);

    // Методы для авторов
    boolean addAuthorBalance(Long authorId, BigDecimal amount);
    boolean processAuthorPayment(Long authorId, BigDecimal amount);
    BigDecimal getAuthorBalance(Long authorId);

    // Методы для начисления автору за заказ
    boolean addAuthorEarning(Long orderId, Long authorId, BigDecimal amount);
    boolean payAuthor(Long authorId, BigDecimal amount);
}