package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.ClientBalance;
import ru.kafpin10.lab_6kursovic.dao.ClientBalanceDAO;
import ru.kafpin10.lab_6kursovic.dao.BaseDao;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class ClientBalanceDAOImpl extends BaseDao implements ClientBalanceDAO {

    @Override
    public Optional<ClientBalance> findByClientId(Long clientId) {
        String sql = "SELECT * FROM publishing.client_balances WHERE client_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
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
        // Пополнение через хранимую процедуру
        String sql = "{call publishing.sp_client_balance_add(?, ?)}";
        try (CallableStatement stmt = prepareCallWithParams(sql, clientId, amount)) {
            stmt.registerOutParameter(3, Types.BOOLEAN);
            stmt.execute();
            return stmt.getBoolean(3);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deductBalance(Long clientId, BigDecimal amount) {
        // Списание — только через sp_order_pay (в рамках оплаты заказа)
        throw new UnsupportedOperationException("Use sp_order_pay for balance deduction");
    }

    @Override
    public boolean createBalance(Long clientId) {
        // Автоматически создаётся процедурой sp_client_balance_add или триггером
        String sql = "INSERT INTO publishing.client_balances (client_id, balance) VALUES (?, 0) ON CONFLICT (client_id) DO NOTHING";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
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