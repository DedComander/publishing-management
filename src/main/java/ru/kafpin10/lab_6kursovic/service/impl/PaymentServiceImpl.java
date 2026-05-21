package ru.kafpin10.lab_6kursovic.service.impl;

import ru.kafpin10.lab_6kursovic.AuthorBalance;
import ru.kafpin10.lab_6kursovic.ClientBalance;
import ru.kafpin10.lab_6kursovic.service.PaymentService;
import ru.kafpin10.lab_6kursovic.impl.AuthorBalanceDAOImpl;
import ru.kafpin10.lab_6kursovic.impl.ClientBalanceDAOImpl;

import java.math.BigDecimal;

public class PaymentServiceImpl implements PaymentService {

    private final ClientBalanceDAOImpl clientBalanceDAO = new ClientBalanceDAOImpl();
    private final AuthorBalanceDAOImpl authorBalanceDAO = new AuthorBalanceDAOImpl();

    // ==================== МЕТОДЫ ДЛЯ КЛИЕНТОВ ====================

    @Override
    public boolean processClientPayment(Long clientId, BigDecimal amount) {
        // Списываем деньги с баланса клиента
        return clientBalanceDAO.deductBalance(clientId, amount);
    }

    @Override
    public boolean addClientBalance(Long clientId, BigDecimal amount) {
        // Убедимся, что запись о балансе существует
        clientBalanceDAO.createBalance(clientId);
        return clientBalanceDAO.addBalance(clientId, amount);
    }

    @Override
    public BigDecimal getClientBalance(Long clientId) {
        var balanceOpt = clientBalanceDAO.findByClientId(clientId);
        return balanceOpt.map(ClientBalance::getBalance).orElse(BigDecimal.ZERO);
    }

    // ==================== МЕТОДЫ ДЛЯ АВТОРОВ ====================

    @Override
    public boolean addAuthorBalance(Long authorId, BigDecimal amount) {
        // Убедимся, что запись о балансе существует
        authorBalanceDAO.createBalance(authorId);
        return authorBalanceDAO.addBalance(authorId, amount);
    }

    @Override
    public boolean processAuthorPayment(Long authorId, BigDecimal amount) {
        // Списываем деньги с баланса автора (если нужно)
        return authorBalanceDAO.deductBalance(authorId, amount);
    }

    @Override
    public BigDecimal getAuthorBalance(Long authorId) {
        var balanceOpt = authorBalanceDAO.findByAuthorId(authorId);
        return balanceOpt.map(AuthorBalance::getBalance).orElse(BigDecimal.ZERO);
    }

    // ==================== МЕТОДЫ ДЛЯ НАЧИСЛЕНИЯ ЗА ЗАКАЗ ====================

    @Override
    public boolean addAuthorEarning(Long orderId, Long authorId, BigDecimal amount) {
        // Начисляем автору деньги за заказ
        authorBalanceDAO.createBalance(authorId);
        return authorBalanceDAO.addBalance(authorId, amount);
    }

    @Override
    public boolean payAuthor(Long authorId, BigDecimal amount) {
        // Выплата автору (списание с баланса)
        return authorBalanceDAO.deductBalance(authorId, amount);
    }
}