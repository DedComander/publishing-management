package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.model.Client;
import ru.kafpin10.lab_6kursovic.dao.ClientDAO;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDAOImpl implements ClientDAO {

    @Override
    public Client create(Client client) {
        String sql = """
            INSERT INTO publishing.clients (full_name, client_type, phone, email, company_name, inn, address, contact_person, created_by)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING client_id, created_at
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, client.getFullName());
            stmt.setString(2, client.getClientType());
            stmt.setString(3, client.getPhone());
            stmt.setString(4, client.getEmail());
            stmt.setString(5, client.getCompanyName());
            stmt.setString(6, client.getInn());
            stmt.setString(7, client.getAddress());
            stmt.setString(8, client.getContactPerson());
            stmt.setString(9, client.getCreatedBy() != null ? client.getCreatedBy() : "SYSTEM");
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                client.setClientId(rs.getLong("client_id"));
                client.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            }
            // Создаём баланс, если его нет
            try (PreparedStatement stmtBal = conn.prepareStatement(
                    "INSERT INTO publishing.client_balances (client_id, balance) VALUES (?, 0) ON CONFLICT (client_id) DO NOTHING")) {
                stmtBal.setLong(1, client.getClientId());
                stmtBal.executeUpdate();
            }
            return client;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean update(Client client) {
        String sql = """
            UPDATE publishing.clients SET
                full_name = ?, phone = ?, email = ?, company_name = ?, inn = ?, address = ?, contact_person = ?,
                updated_at = NOW(), updated_by = CURRENT_USER
            WHERE client_id = ?
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, client.getFullName());
            stmt.setString(2, client.getPhone());
            stmt.setString(3, client.getEmail());
            stmt.setString(4, client.getCompanyName());
            stmt.setString(5, client.getInn());
            stmt.setString(6, client.getAddress());
            stmt.setString(7, client.getContactPerson());
            stmt.setLong(8, client.getClientId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "UPDATE publishing.clients SET is_deleted = true, deleted_at = NOW() WHERE client_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Optional<Client> findById(Long id) {
        String sql = "SELECT * FROM publishing.clients WHERE client_id = ? AND is_deleted = false";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return Optional.of(mapResultSet(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Client> findAll() {
        List<Client> list = new ArrayList<>();
        String sql = "SELECT * FROM publishing.clients WHERE is_deleted = false ORDER BY full_name";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        String sql = "SELECT * FROM publishing.clients WHERE email = ? AND is_deleted = false";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return Optional.of(mapResultSet(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public Optional<Client> findByInn(String inn) {
        String sql = "SELECT * FROM publishing.clients WHERE inn = ? AND is_deleted = false";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, inn);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return Optional.of(mapResultSet(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    private Client mapResultSet(ResultSet rs) throws SQLException {
        Timestamp createdAt = rs.getTimestamp("created_at");
        return new Client(
                rs.getLong("client_id"),
                rs.getString("client_type"),
                rs.getString("full_name"),
                rs.getString("company_name"),
                rs.getString("inn"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("address"),
                rs.getString("contact_person"),
                createdAt != null ? createdAt.toLocalDateTime() : null,
                rs.getString("created_by")
        );
    }
}