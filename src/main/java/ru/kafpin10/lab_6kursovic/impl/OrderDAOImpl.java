package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.Order;
import ru.kafpin10.lab_6kursovic.OrderDAO;
import ru.kafpin10.lab_6kursovic.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDAOImpl implements OrderDAO {

    @Override
    public Order create(Order order) {
        String sql = "INSERT INTO publishing.orders (order_number, client_id, product_type_id, paper_type_id, " +
                "format, page_count, circulation, color_type, unit_price_snap, paper_price_snap, " +
                "total_cost, order_status, order_date, deadline_date, notes, created_by, title) " +  // title в конце
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING order_id, created_at";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, order.getOrderNumber());
            stmt.setLong(2, order.getClientId());
            stmt.setLong(3, order.getProductTypeId());
            stmt.setLong(4, order.getPaperTypeId());
            stmt.setString(5, order.getFormat());
            stmt.setInt(6, order.getPageCount());
            stmt.setInt(7, order.getCirculation());
            stmt.setString(8, order.getColorType());
            stmt.setBigDecimal(9, order.getUnitPriceSnap());
            stmt.setBigDecimal(10, order.getPaperPriceSnap());
            stmt.setBigDecimal(11, order.getTotalCost());
            stmt.setString(12, order.getOrderStatus() != null ? order.getOrderStatus() : "NEW");
            stmt.setDate(13, Date.valueOf(order.getOrderDate()));
            stmt.setDate(14, Date.valueOf(order.getDeadlineDate()));
            stmt.setString(15, order.getNotes());
            stmt.setString(16, order.getCreatedBy() != null ? order.getCreatedBy() : "CURRENT_USER");
            stmt.setString(17, order.getTitle());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                order.setOrderId(rs.getLong("order_id"));
                order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            }
            return order;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Optional<Order> findById(Long id) {
        String sql = "SELECT o.*, c.full_name as client_name, c.company_name, " +
                "pt.type_name as product_type_name, " +
                "p.paper_name " +
                "FROM publishing.orders o " +
                "LEFT JOIN publishing.clients c ON o.client_id = c.client_id " +
                "LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id " +
                "LEFT JOIN publishing.paper_types p ON o.paper_type_id = p.paper_type_id " +
                "WHERE o.order_id = ? AND o.is_deleted = false";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Order> findAll() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.full_name as client_name, c.company_name, " +
                "pt.type_name as product_type_name, " +
                "p.paper_name " +
                "FROM publishing.orders o " +
                "LEFT JOIN publishing.clients c ON o.client_id = c.client_id " +
                "LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id " +
                "LEFT JOIN publishing.paper_types p ON o.paper_type_id = p.paper_type_id " +
                "WHERE o.is_deleted = false " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    @Override
    public boolean update(Order order) {
        String sql = "UPDATE publishing.orders SET client_id = ?, product_type_id = ?, paper_type_id = ?, " +
                "format = ?, page_count = ?, circulation = ?, color_type = ?, " +
                "unit_price_snap = ?, paper_price_snap = ?, total_cost = ?, " +
                "order_status = ?, deadline_date = ?, completion_date = ?, notes = ?, " +
                "updated_at = NOW(), updated_by = CURRENT_USER " +
                "WHERE order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, order.getClientId());
            stmt.setLong(2, order.getProductTypeId());
            stmt.setLong(3, order.getPaperTypeId());
            stmt.setString(4, order.getFormat());
            stmt.setInt(5, order.getPageCount());
            stmt.setInt(6, order.getCirculation());
            stmt.setString(7, order.getColorType());
            stmt.setBigDecimal(8, order.getUnitPriceSnap());
            stmt.setBigDecimal(9, order.getPaperPriceSnap());
            stmt.setBigDecimal(10, order.getTotalCost());
            stmt.setString(11, order.getOrderStatus());
            stmt.setDate(12, Date.valueOf(order.getDeadlineDate()));
            stmt.setDate(13, order.getCompletionDate() != null ? Date.valueOf(order.getCompletionDate()) : null);
            stmt.setString(14, order.getNotes());
            stmt.setLong(15, order.getOrderId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "UPDATE publishing.orders SET is_deleted = true, deleted_at = NOW() WHERE order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Order> findByStatus(String status) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.full_name as client_name, c.company_name, " +
                "pt.type_name as product_type_name, " +
                "p.paper_name " +
                "FROM publishing.orders o " +
                "LEFT JOIN publishing.clients c ON o.client_id = c.client_id " +
                "LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id " +
                "LEFT JOIN publishing.paper_types p ON o.paper_type_id = p.paper_type_id " +
                "WHERE o.order_status = ? AND o.is_deleted = false";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    @Override
    public List<Order> findByClient(Long clientId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.full_name as client_name, c.company_name, " +
                "pt.type_name as product_type_name, " +
                "p.paper_name " +
                "FROM publishing.orders o " +
                "LEFT JOIN publishing.clients c ON o.client_id = c.client_id " +
                "LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id " +
                "LEFT JOIN publishing.paper_types p ON o.paper_type_id = p.paper_type_id " +
                "WHERE o.client_id = ? AND o.is_deleted = false";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, clientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    @Override
    public List<Order> findByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.full_name as client_name, c.company_name, " +
                "pt.type_name as product_type_name, " +
                "p.paper_name " +
                "FROM publishing.orders o " +
                "LEFT JOIN publishing.clients c ON o.client_id = c.client_id " +
                "LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id " +
                "LEFT JOIN publishing.paper_types p ON o.paper_type_id = p.paper_type_id " +
                "WHERE o.order_date BETWEEN ? AND ? AND o.is_deleted = false";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    @Override
    public List<Order> findByAuthor(Long authorId) {
        List<Order> orders = new ArrayList<>();
        String sql = """
        SELECT o.*, COALESCE(c.full_name, c.company_name) as client_name,
               pt.type_name as product_type_name, pp.paper_name
        FROM publishing.orders o
        LEFT JOIN publishing.clients c ON o.client_id = c.client_id
        LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id
        LEFT JOIN publishing.paper_types pp ON o.paper_type_id = pp.paper_type_id
        WHERE o.order_id IN (SELECT order_id FROM publishing.order_authors WHERE author_id = ?)
          AND o.is_deleted = false
        ORDER BY o.order_date DESC
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, authorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        String clientName = rs.getString("client_name");
        if (clientName == null || clientName.isEmpty()) {
            clientName = rs.getString("company_name");
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        Date completionDate = rs.getDate("completion_date");

        // ПОРЯДОК ПАРАМЕТРОВ СООТВЕТСТВУЕТ ВАШЕМУ КОНСТРУКТОРУ
        // title идёт ПОСЛЕДНИМ параметром!
        return new Order(
                rs.getLong("order_id"),                    // orderId
                rs.getString("order_number"),              // orderNumber
                rs.getLong("client_id"),                   // clientId
                clientName,                                // clientName
                rs.getLong("product_type_id"),             // productTypeId
                rs.getString("product_type_name"),         // productTypeName
                rs.getLong("paper_type_id"),               // paperTypeId
                rs.getString("paper_name"),                // paperName
                rs.getString("format"),                    // format
                rs.getInt("page_count"),                   // pageCount
                rs.getInt("circulation"),                  // circulation
                rs.getString("color_type"),                // colorType
                rs.getDate("order_date").toLocalDate(),    // orderDate
                rs.getDate("deadline_date").toLocalDate(), // deadlineDate
                completionDate != null ? completionDate.toLocalDate() : null, // completionDate
                rs.getString("order_status"),              // orderStatus
                rs.getBigDecimal("unit_price_snap"),       // unitPriceSnap
                rs.getBigDecimal("paper_price_snap"),      // paperPriceSnap
                rs.getBigDecimal("total_cost"),            // totalCost
                rs.getString("notes"),                     // notes
                createdAt != null ? createdAt.toLocalDateTime() : null, // createdAt
                rs.getString("created_by"),                // createdBy
                rs.getString("title")                      // title (ПОСЛЕДНИЙ!)
        );
    }


}