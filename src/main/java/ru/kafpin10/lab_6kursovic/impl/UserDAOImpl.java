package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.User;
import ru.kafpin10.lab_6kursovic.UserDAO;
import ru.kafpin10.lab_6kursovic.util.DatabaseConnection;

import java.sql.*;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {

    @Override
    public Optional<User> findByPhone(String phone) {
        String sql = "SELECT * FROM publishing.users WHERE phone = ? AND is_active = true";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, phone);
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
        Optional<User> userOpt = findByPhone(phone);
        if (userOpt.isEmpty()) return false;
        User user = userOpt.get();
        // В реальном проекте нужно сравнивать хэш, здесь просто сравнение строк
        return password.equals(user.getPasswordHash());
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM publishing.users WHERE user_id = ? AND is_active = true";
        try (Connection conn = DatabaseConnection.getConnection();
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
        return new User(
                rs.getLong("user_id"),
                rs.getString("phone"),
                rs.getString("password_hash"),
                rs.getString("role"),
                rs.getLong("related_id"),
                createdAt != null ? createdAt.toLocalDateTime() : null,
                rs.getBoolean("is_active")
        );
    }
}