package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.model.Payment;
import ru.kafpin10.lab_6kursovic.dao.PaymentDAO;
import ru.kafpin10.lab_6kursovic.dao.BaseDao;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PaymentDAOImpl extends BaseDao implements PaymentDAO {

    @Override
    public Payment create(Payment payment) {
        // Создание платежа — только через sp_order_pay (в OrderDAOImpl)
        throw new UnsupportedOperationException("Payments created only via sp_order_pay");
    }

    @Override
    public Optional<Payment> findById(Long id) {
        String sql = "SELECT * FROM publishing.payments WHERE payment_id = ? AND is_deleted = false";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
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
        try (Connection conn = DatabaseManager.getInstance().getConnection();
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
        try (Connection conn = DatabaseManager.getInstance().getConnection();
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
        try (Connection conn = DatabaseManager.getInstance().getConnection();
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
        // Платежи не редактируются (только отмена/возврат через процедуры)
        throw new UnsupportedOperationException("Payments not editable directly");
    }

    @Override
    public boolean delete(Long id) {
        String sql = "{call publishing.sp_payment_cancel(?)}";
        try (CallableStatement stmt = prepareCallWithParams(sql, id)) {
            stmt.execute();
            return true;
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