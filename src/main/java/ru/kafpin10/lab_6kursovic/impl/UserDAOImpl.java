package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.model.User;
import ru.kafpin10.lab_6kursovic.dao.UserDAO;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.sql.*;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {

    @Override
    public Optional<User> findByPhone(String phone) {
        String sql = "SELECT user_id, phone, password_hash, role, related_id, created_at, is_active FROM publishing.users WHERE phone = ? AND is_active = true";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, phone);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getLong("user_id"));
                user.setPhone(rs.getString("phone"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setRole(rs.getString("role"));
                user.setRelatedId(rs.getLong("related_id"));
                user.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
                user.setIsActive(rs.getBoolean("is_active"));
                return Optional.of(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findByDbLogin(String dbLogin) {
        String sql = "SELECT user_id, phone, password_hash, role, related_id, created_at, is_active FROM publishing.users WHERE db_login = ? AND is_active = true";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dbLogin);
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
    public boolean authenticate(String phone, String password) {
        // Теперь аутентификация только через таблицу, без попытки переподключения к БД
        Optional<User> user = findByPhone(phone);
        return user.isPresent() && password.equals(user.get().getPasswordHash());
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT user_id, phone, password_hash, role, related_id, created_at, is_active FROM publishing.users WHERE user_id = ? AND is_active = true";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    private User mapRow(ResultSet rs) throws SQLException {
        Timestamp createdAt = rs.getTimestamp("created_at");
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setPhone(rs.getString("phone"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setRelatedId(rs.getLong("related_id"));
        user.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
        user.setIsActive(rs.getBoolean("is_active"));
        return user;
    }
}