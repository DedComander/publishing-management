package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.model.Author;
import ru.kafpin10.lab_6kursovic.dao.AuthorDAO;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDAOImpl implements AuthorDAO {

    @Override
    public Author create(Author author) {
        String sql = """
            INSERT INTO publishing.authors (full_name, birth_date, email, phone, biography, created_by)
            VALUES (?, ?, ?, ?, ?, ?)
            RETURNING author_id, created_at
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, author.getFullName());
            stmt.setDate(2, author.getBirthDate() != null ? Date.valueOf(author.getBirthDate()) : null);
            stmt.setString(3, author.getEmail());
            stmt.setString(4, author.getPhone());
            stmt.setString(5, author.getBiography());
            stmt.setString(6, author.getCreatedBy() != null ? author.getCreatedBy() : "SYSTEM");
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                author.setAuthorId(rs.getLong("author_id"));
                author.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            }
            // Создаём баланс
            try (PreparedStatement stmtBal = conn.prepareStatement(
                    "INSERT INTO publishing.author_balances (author_id, balance) VALUES (?, 0) ON CONFLICT (author_id) DO NOTHING")) {
                stmtBal.setLong(1, author.getAuthorId());
                stmtBal.executeUpdate();
            }
            return author;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean update(Author author) {
        String sql = """
            UPDATE publishing.authors SET
                full_name = ?, birth_date = ?, email = ?, phone = ?, biography = ?,
                updated_at = NOW(), updated_by = CURRENT_USER
            WHERE author_id = ? AND is_deleted = false
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, author.getFullName());
            stmt.setDate(2, author.getBirthDate() != null ? Date.valueOf(author.getBirthDate()) : null);
            stmt.setString(3, author.getEmail());
            stmt.setString(4, author.getPhone());
            stmt.setString(5, author.getBiography());
            stmt.setLong(6, author.getAuthorId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "UPDATE publishing.authors SET is_deleted = true, deleted_at = NOW() WHERE author_id = ?";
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
    public Optional<Author> findById(Long id) {
        String sql = "SELECT * FROM publishing.authors WHERE author_id = ? AND is_deleted = false";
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
    public List<Author> findAll() {
        List<Author> list = new ArrayList<>();
        String sql = "SELECT * FROM publishing.authors WHERE is_deleted = false ORDER BY full_name";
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
    public Optional<Author> findByEmail(String email) {
        String sql = "SELECT * FROM publishing.authors WHERE email = ? AND is_deleted = false";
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

    private Author mapResultSet(ResultSet rs) throws SQLException {
        Timestamp createdAt = rs.getTimestamp("created_at");
        Date birthDate = rs.getDate("birth_date");
        return new Author(
                rs.getLong("author_id"),
                rs.getString("full_name"),
                birthDate != null ? birthDate.toLocalDate() : null,
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("biography"),
                createdAt != null ? createdAt.toLocalDateTime() : null,
                rs.getString("created_by"),
                rs.getBoolean("is_deleted")
        );
    }
}