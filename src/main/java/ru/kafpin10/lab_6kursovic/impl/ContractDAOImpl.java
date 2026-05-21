package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.Contract;
import ru.kafpin10.lab_6kursovic.ContractDAO;
import ru.kafpin10.lab_6kursovic.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContractDAOImpl implements ContractDAO {

    @Override
    public Contract create(Contract contract) {
        String sql = """
            INSERT INTO publishing.contracts 
            (order_id, contract_number, contract_date, total_amount, advance_amount,
             signed_date, expiry_date, contract_status, file_path, notes, created_by)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING contract_id, created_at
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, contract.getOrderId());
            stmt.setString(2, contract.getContractNumber());
            stmt.setDate(3, Date.valueOf(contract.getContractDate()));
            stmt.setBigDecimal(4, contract.getTotalAmount());
            stmt.setBigDecimal(5, contract.getAdvanceAmount());
            stmt.setDate(6, contract.getSignedDate() != null ? Date.valueOf(contract.getSignedDate()) : null);
            stmt.setDate(7, contract.getExpiryDate() != null ? Date.valueOf(contract.getExpiryDate()) : null);
            stmt.setString(8, contract.getContractStatus());
            stmt.setString(9, contract.getFilePath());
            stmt.setString(10, contract.getNotes());
            stmt.setString(11, contract.getCreatedBy() != null ? contract.getCreatedBy() : "SYSTEM");
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                contract.setContractId(rs.getLong("contract_id"));
                contract.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            }
            return contract;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Optional<Contract> findById(Long id) {
        String sql = "SELECT * FROM publishing.contracts WHERE contract_id = ? AND is_deleted = false";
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
    public Optional<Contract> findByOrderId(Long orderId) {
        String sql = "SELECT * FROM publishing.contracts WHERE order_id = ? AND is_deleted = false";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, orderId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Contract> findAll() {
        List<Contract> list = new ArrayList<>();
        String sql = "SELECT * FROM publishing.contracts WHERE is_deleted = false ORDER BY contract_date DESC";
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
    public boolean update(Contract contract) {
        String sql = """
            UPDATE publishing.contracts 
            SET order_id = ?, contract_number = ?, contract_date = ?, total_amount = ?, advance_amount = ?,
                signed_date = ?, expiry_date = ?, contract_status = ?, file_path = ?, notes = ?,
                updated_at = NOW(), updated_by = CURRENT_USER
            WHERE contract_id = ?
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, contract.getOrderId());
            stmt.setString(2, contract.getContractNumber());
            stmt.setDate(3, Date.valueOf(contract.getContractDate()));
            stmt.setBigDecimal(4, contract.getTotalAmount());
            stmt.setBigDecimal(5, contract.getAdvanceAmount());
            stmt.setDate(6, contract.getSignedDate() != null ? Date.valueOf(contract.getSignedDate()) : null);
            stmt.setDate(7, contract.getExpiryDate() != null ? Date.valueOf(contract.getExpiryDate()) : null);
            stmt.setString(8, contract.getContractStatus());
            stmt.setString(9, contract.getFilePath());
            stmt.setString(10, contract.getNotes());
            stmt.setLong(11, contract.getContractId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "UPDATE publishing.contracts SET is_deleted = true, deleted_at = NOW() WHERE contract_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Contract mapRow(ResultSet rs) throws SQLException {
        Timestamp createdAt = rs.getTimestamp("created_at");
        return new Contract(
                rs.getLong("contract_id"),
                rs.getLong("order_id"),
                rs.getString("contract_number"),
                rs.getDate("contract_date").toLocalDate(),
                rs.getBigDecimal("total_amount"),
                rs.getBigDecimal("advance_amount"),
                rs.getDate("signed_date") != null ? rs.getDate("signed_date").toLocalDate() : null,
                rs.getDate("expiry_date") != null ? rs.getDate("expiry_date").toLocalDate() : null,
                rs.getString("contract_status"),
                rs.getString("file_path"),
                rs.getString("notes"),
                createdAt != null ? createdAt.toLocalDateTime() : null,
                rs.getString("created_by")
        );
    }
}