package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.model.Contract;
import ru.kafpin10.lab_6kursovic.dao.ContractDAO;
import ru.kafpin10.lab_6kursovic.dao.BaseDao;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContractDAOImpl extends BaseDao implements ContractDAO {

    @Override
    public Contract create(Contract contract) {
        String sql = "{call publishing.sp_contract_create(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement stmt = prepareCallWithParams(sql,
                contract.getOrderId(),
                contract.getContractNumber(),
                contract.getContractDate(),
                contract.getTotalAmount(),
                contract.getAdvanceAmount(),
                contract.getSignedDate(),
                contract.getExpiryDate(),
                contract.getContractStatus(),
                contract.getFilePath(),
                contract.getNotes(),
                contract.getCreatedBy())) {

            stmt.registerOutParameter(12, Types.BIGINT);
            stmt.execute();

            contract.setContractId(stmt.getLong(12));
            return contract;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Optional<Contract> findById(Long id) {
        String sql = "SELECT * FROM publishing.contracts WHERE contract_id = ? AND is_deleted = false";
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
    public Optional<Contract> findByOrderId(Long orderId) {
        String sql = "SELECT * FROM publishing.contracts WHERE order_id = ? AND is_deleted = false";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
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
    public boolean update(Contract contract) {
        String sql = "{call publishing.sp_contract_update(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement stmt = prepareCallWithParams(sql,
                contract.getContractId(),
                contract.getContractNumber(),
                contract.getContractDate(),
                contract.getTotalAmount(),
                contract.getAdvanceAmount(),
                contract.getSignedDate(),
                contract.getExpiryDate(),
                contract.getContractStatus(),
                contract.getFilePath(),
                contract.getNotes())) {
            stmt.execute();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "{call publishing.sp_contract_delete(?)}";
        try (CallableStatement stmt = prepareCallWithParams(sql, id)) {
            stmt.execute();
            return true;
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