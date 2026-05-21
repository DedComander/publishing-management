package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.AuthorBalance;
import ru.kafpin10.lab_6kursovic.AuthorBalanceDAO;
import ru.kafpin10.lab_6kursovic.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class AuthorBalanceDAOImpl implements AuthorBalanceDAO {

    @Override
    public Optional<AuthorBalance> findByAuthorId(Long authorId) {
        String sql = "SELECT * FROM publishing.author_balances WHERE author_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, authorId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public boolean addBalance(Long authorId, BigDecimal amount) {
        String sql = "UPDATE publishing.author_balances SET balance = balance + ?, updated_at = NOW() WHERE author_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, amount);
            stmt.setLong(2, authorId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deductBalance(Long authorId, BigDecimal amount) {
        String sql = "UPDATE publishing.author_balances SET balance = balance - ?, updated_at = NOW() WHERE author_id = ? AND balance >= ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, amount);
            stmt.setLong(2, authorId);
            stmt.setBigDecimal(3, amount);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean createBalance(Long authorId) {
        String sql = "INSERT INTO publishing.author_balances (author_id, balance) VALUES (?, 0) ON CONFLICT (author_id) DO NOTHING";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, authorId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private AuthorBalance mapRow(ResultSet rs) throws SQLException {
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        return new AuthorBalance(
                rs.getLong("author_id"),
                rs.getBigDecimal("balance"),
                updatedAt != null ? updatedAt.toLocalDateTime() : null
        );
    }
}