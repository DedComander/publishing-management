package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.Payment;
import ru.kafpin10.lab_6kursovic.PaymentDAO;
import ru.kafpin10.lab_6kursovic.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PaymentDAOImpl implements PaymentDAO {

    @Override
    public Payment create(Payment payment) {
        String sql = """
            INSERT INTO publishing.payments 
            (order_id, contract_id, amount, payment_date, payment_type, payment_status, transaction_ref, notes, created_by)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING payment_id, created_at
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, payment.getOrderId());
            if (payment.getContractId() != null) stmt.setLong(2, payment.getContractId());
            else stmt.setNull(2, Types.BIGINT);
            stmt.setBigDecimal(3, payment.getAmount());
            stmt.setDate(4, Date.valueOf(payment.getPaymentDate()));
            stmt.setString(5, payment.getPaymentType());
            stmt.setString(6, payment.getPaymentStatus());
            stmt.setString(7, payment.getTransactionRef());
            stmt.setString(8, payment.getNotes());
            stmt.setString(9, payment.getCreatedBy() != null ? payment.getCreatedBy() : "SYSTEM");
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                payment.setPaymentId(rs.getLong("payment_id"));
                payment.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            }
            return payment;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Optional<Payment> findById(Long id) {
        String sql = "SELECT * FROM publishing.payments WHERE payment_id = ? AND is_deleted = false";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Payment> findAll() {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM publishing.payments WHERE is_deleted = false ORDER BY payment_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Payment> findByOrder(Long orderId) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM publishing.payments WHERE order_id = ? AND is_deleted = false";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, orderId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Payment> findByDateRange(LocalDate start, LocalDate end) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM publishing.payments WHERE payment_date BETWEEN ? AND ? AND is_deleted = false";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(start));
            stmt.setDate(2, Date.valueOf(end));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean update(Payment payment) {
        String sql = """
            UPDATE publishing.payments 
            SET order_id = ?, contract_id = ?, amount = ?, payment_date = ?, payment_type = ?,
                payment_status = ?, transaction_ref = ?, notes = ?,
                updated_at = NOW(), updated_by = CURRENT_USER
            WHERE payment_id = ?
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, payment.getOrderId());
            if (payment.getContractId() != null) stmt.setLong(2, payment.getContractId());
            else stmt.setNull(2, Types.BIGINT);
            stmt.setBigDecimal(3, payment.getAmount());
            stmt.setDate(4, Date.valueOf(payment.getPaymentDate()));
            stmt.setString(5, payment.getPaymentType());
            stmt.setString(6, payment.getPaymentStatus());
            stmt.setString(7, payment.getTransactionRef());
            stmt.setString(8, payment.getNotes());
            stmt.setLong(9, payment.getPaymentId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "UPDATE publishing.payments SET is_deleted = true, deleted_at = NOW() WHERE payment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Timestamp createdAt = rs.getTimestamp("created_at");
        Long contractId = rs.getLong("contract_id");
        if (rs.wasNull()) contractId = null;
        return new Payment(
                rs.getLong("payment_id"),
                rs.getLong("order_id"),
                contractId,
                rs.getBigDecimal("amount"),
                rs.getDate("payment_date").toLocalDate(),
                rs.getString("payment_type"),
                rs.getString("payment_status"),
                rs.getString("transaction_ref"),
                rs.getString("notes"),
                createdAt != null ? createdAt.toLocalDateTime() : null,
                rs.getString("created_by")
        );
    }
}