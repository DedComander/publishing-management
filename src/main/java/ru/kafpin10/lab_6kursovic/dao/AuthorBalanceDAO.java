package ru.kafpin10.lab_6kursovic.dao;

import ru.kafpin10.lab_6kursovic.AuthorBalance;

import java.math.BigDecimal;
import java.util.Optional;

public interface AuthorBalanceDAO {
    Optional<AuthorBalance> findByAuthorId(Long authorId);
    boolean addBalance(Long authorId, BigDecimal amount);
    boolean deductBalance(Long authorId, BigDecimal amount);
    boolean createBalance(Long authorId);
}