package ru.kafpin10.lab_6kursovic.service.impl;

import ru.kafpin10.lab_6kursovic.service.PaymentService;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PaymentServiceImpl implements PaymentService {

    @Override
    public boolean addClientBalance(Long clientId, BigDecimal amount) {
        String sql = "UPDATE publishing.client_balances SET balance = balance + ? WHERE client_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, amount);
            stmt.setLong(2, clientId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public BigDecimal getClientBalance(Long clientId) {
        String sql = "SELECT balance FROM publishing.client_balances WHERE client_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, clientId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getBigDecimal("balance");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    @Override
    public boolean processClientPayment(Long clientId, BigDecimal amount) {
        return addClientBalance(clientId, amount.negate());
    }

    @Override
    public BigDecimal getAuthorBalance(Long authorId) {
        String sql = "SELECT balance FROM publishing.author_balances WHERE author_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, authorId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getBigDecimal("balance");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    @Override
    public boolean addAuthorBalance(Long authorId, BigDecimal amount) {
        String sql = "UPDATE publishing.author_balances SET balance = balance + ? WHERE author_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, amount);
            stmt.setLong(2, authorId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean processAuthorPayment(Long authorId, BigDecimal amount) {
        return addAuthorBalance(authorId, amount.negate());
    }

    // Авторам начисляем только через payOrder
    @Override
    public boolean addAuthorEarning(Long orderId, Long authorId, BigDecimal amount) {
        return addAuthorBalance(authorId, amount);
    }

    @Override
    public boolean payAuthor(Long authorId, BigDecimal amount) {
        return processAuthorPayment(authorId, amount);
    }
}