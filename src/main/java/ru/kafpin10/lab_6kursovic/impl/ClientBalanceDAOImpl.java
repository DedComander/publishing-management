package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.ClientBalance;
import ru.kafpin10.lab_6kursovic.ClientBalanceDAO;
import ru.kafpin10.lab_6kursovic.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class ClientBalanceDAOImpl implements ClientBalanceDAO {

    @Override
    public Optional<ClientBalance> findByClientId(Long clientId) {
        String sql = "SELECT * FROM publishing.client_balances WHERE client_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, clientId);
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
    public boolean addBalance(Long clientId, BigDecimal amount) {
        String sql = "UPDATE publishing.client_balances SET balance = balance + ?, updated_at = NOW() WHERE client_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, amount);
            stmt.setLong(2, clientId);
            int updated = stmt.executeUpdate();
            return updated > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deductBalance(Long clientId, BigDecimal amount) {
        String sql = "UPDATE publishing.client_balances SET balance = balance - ?, updated_at = NOW() WHERE client_id = ? AND balance >= ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, amount);
            stmt.setLong(2, clientId);
            stmt.setBigDecimal(3, amount);
            int updated = stmt.executeUpdate();
            return updated > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean createBalance(Long clientId) {
        String sql = "INSERT INTO publishing.client_balances (client_id, balance) VALUES (?, 0) ON CONFLICT (client_id) DO NOTHING";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, clientId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private ClientBalance mapRow(ResultSet rs) throws SQLException {
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        return new ClientBalance(
                rs.getLong("client_id"),
                rs.getBigDecimal("balance"),
                updatedAt != null ? updatedAt.toLocalDateTime() : null
        );
    }
}