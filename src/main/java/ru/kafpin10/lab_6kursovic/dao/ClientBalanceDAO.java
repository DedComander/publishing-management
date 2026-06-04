package ru.kafpin10.lab_6kursovic.dao;

import ru.kafpin10.lab_6kursovic.ClientBalance;

import java.math.BigDecimal;
import java.util.Optional;

public interface ClientBalanceDAO {
    Optional<ClientBalance> findByClientId(Long clientId);
    boolean addBalance(Long clientId, BigDecimal amount);
    boolean deductBalance(Long clientId, BigDecimal amount);
    boolean createBalance(Long clientId);
}