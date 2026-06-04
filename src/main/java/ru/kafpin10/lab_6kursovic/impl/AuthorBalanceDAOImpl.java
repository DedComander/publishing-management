package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.AuthorBalance;
import ru.kafpin10.lab_6kursovic.dao.AuthorBalanceDAO;
import ru.kafpin10.lab_6kursovic.dao.BaseDao;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class AuthorBalanceDAOImpl extends BaseDao implements AuthorBalanceDAO {

    @Override
    public Optional<AuthorBalance> findByAuthorId(Long authorId) {
        String sql = "SELECT * FROM publishing.author_balances WHERE author_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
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
        // Начисление — только через sp_order_pay (автоматически 10%)
        throw new UnsupportedOperationException("Author earnings added automatically via sp_order_pay");
    }

    @Override
    public boolean deductBalance(Long authorId, BigDecimal amount) {
        // Выплата автору — через процедуру
        String sql = "{call publishing.sp_author_payout(?, ?)}";
        try (CallableStatement stmt = prepareCallWithParams(sql, authorId, amount)) {
            stmt.registerOutParameter(3, Types.BOOLEAN);
            stmt.execute();
            return stmt.getBoolean(3);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean createBalance(Long authorId) {
        String sql = "INSERT INTO publishing.author_balances (author_id, balance) VALUES (?, 0) ON CONFLICT (author_id) DO NOTHING";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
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