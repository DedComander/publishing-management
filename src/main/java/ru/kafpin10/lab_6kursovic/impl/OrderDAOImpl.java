package ru.kafpin10.lab_6kursovic.impl;

import ru.kafpin10.lab_6kursovic.model.Order;
import ru.kafpin10.lab_6kursovic.dao.OrderDAO;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDAOImpl implements OrderDAO {

    // ==================== CRUD ====================

    @Override
    public Order create(Order order) {
        String sql = """
            INSERT INTO publishing.orders (
                order_number, title, client_id, product_type_id, paper_type_id,
                format, page_count, circulation, color_type,
                unit_price_snap, paper_price_snap, total_cost,
                status_id, order_date, deadline_date, notes, created_by
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, ?, ?, ?, ?)
            RETURNING order_id, order_number, created_at
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String orderNumber = generateOrderNumber(conn);
            stmt.setString(1, orderNumber);
            stmt.setString(2, order.getTitle());
            stmt.setLong(3, order.getClientId());
            stmt.setLong(4, order.getProductTypeId());
            stmt.setLong(5, order.getPaperTypeId());
            stmt.setString(6, order.getFormat());
            stmt.setInt(7, order.getPageCount());
            stmt.setInt(8, order.getCirculation());
            stmt.setString(9, order.getColorType());
            stmt.setBigDecimal(10, order.getUnitPriceSnap());
            stmt.setBigDecimal(11, order.getPaperPriceSnap());
            stmt.setBigDecimal(12, order.getTotalCost());
            stmt.setDate(13, Date.valueOf(order.getOrderDate()));
            stmt.setDate(14, Date.valueOf(order.getDeadlineDate()));
            stmt.setString(15, order.getNotes());
            stmt.setString(16, order.getCreatedBy() != null ? order.getCreatedBy() : "SYSTEM");

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                order.setOrderId(rs.getLong("order_id"));
                order.setOrderNumber(rs.getString("order_number"));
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
        String sql = """
            SELECT o.*, 
                   COALESCE(c.full_name, c.company_name) as client_name,
                   pt.type_name as product_type_name, 
                   pp.paper_name,
                   os.status_code as order_status
            FROM publishing.orders o
            LEFT JOIN publishing.clients c ON o.client_id = c.client_id
            LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id
            LEFT JOIN publishing.paper_types pp ON o.paper_type_id = pp.paper_type_id
            LEFT JOIN publishing.order_statuses os ON o.status_id = os.status_id
            WHERE o.order_id = ? AND o.is_deleted = false
            """;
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
    public List<Order> findAll() {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, 
                   COALESCE(c.full_name, c.company_name) as client_name,
                   pt.type_name as product_type_name, 
                   pp.paper_name,
                   os.status_code as order_status
            FROM publishing.orders o
            LEFT JOIN publishing.clients c ON o.client_id = c.client_id
            LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id
            LEFT JOIN publishing.paper_types pp ON o.paper_type_id = pp.paper_type_id
            LEFT JOIN publishing.order_statuses os ON o.status_id = os.status_id
            WHERE o.is_deleted = false
            ORDER BY o.order_date DESC
            """;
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
    public boolean update(Order order) {
        String sql = """
            UPDATE publishing.orders SET
                title = ?, product_type_id = ?, paper_type_id = ?,
                format = ?, page_count = ?, circulation = ?, color_type = ?,
                deadline_date = ?, notes = ?,
                updated_at = NOW(), updated_by = CURRENT_USER
            WHERE order_id = ? AND is_deleted = false
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, order.getTitle());
            stmt.setLong(2, order.getProductTypeId());
            stmt.setLong(3, order.getPaperTypeId());
            stmt.setString(4, order.getFormat());
            stmt.setInt(5, order.getPageCount());
            stmt.setInt(6, order.getCirculation());
            stmt.setString(7, order.getColorType());
            stmt.setDate(8, Date.valueOf(order.getDeadlineDate()));
            stmt.setString(9, order.getNotes());
            stmt.setLong(10, order.getOrderId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "UPDATE publishing.orders SET is_deleted = true, deleted_at = NOW() WHERE order_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==================== ФИЛЬТРЫ ====================

    @Override
    public List<Order> findByStatus(String statusCode) {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, 
                   COALESCE(c.full_name, c.company_name) as client_name,
                   pt.type_name as product_type_name, 
                   pp.paper_name,
                   os.status_code as order_status
            FROM publishing.orders o
            LEFT JOIN publishing.clients c ON o.client_id = c.client_id
            LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id
            LEFT JOIN publishing.paper_types pp ON o.paper_type_id = pp.paper_type_id
            LEFT JOIN publishing.order_statuses os ON o.status_id = os.status_id
            WHERE os.status_code = ? AND o.is_deleted = false
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, statusCode);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Order> findByClient(Long clientId) {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, 
                   COALESCE(c.full_name, c.company_name) as client_name,
                   pt.type_name as product_type_name, 
                   pp.paper_name,
                   os.status_code as order_status
            FROM publishing.orders o
            LEFT JOIN publishing.clients c ON o.client_id = c.client_id
            LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id
            LEFT JOIN publishing.paper_types pp ON o.paper_type_id = pp.paper_type_id
            LEFT JOIN publishing.order_statuses os ON o.status_id = os.status_id
            WHERE o.client_id = ? AND o.is_deleted = false
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, clientId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Order> findByDateRange(LocalDate start, LocalDate end) {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, 
                   COALESCE(c.full_name, c.company_name) as client_name,
                   pt.type_name as product_type_name, 
                   pp.paper_name,
                   os.status_code as order_status
            FROM publishing.orders o
            LEFT JOIN publishing.clients c ON o.client_id = c.client_id
            LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id
            LEFT JOIN publishing.paper_types pp ON o.paper_type_id = pp.paper_type_id
            LEFT JOIN publishing.order_statuses os ON o.status_id = os.status_id
            WHERE o.order_date BETWEEN ? AND ? AND o.is_deleted = false
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(start));
            stmt.setDate(2, Date.valueOf(end));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Order> findByAuthor(Long authorId) {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, 
                   COALESCE(c.full_name, c.company_name) as client_name,
                   pt.type_name as product_type_name, 
                   pp.paper_name,
                   os.status_code as order_status
            FROM publishing.orders o
            LEFT JOIN publishing.clients c ON o.client_id = c.client_id
            LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id
            LEFT JOIN publishing.paper_types pp ON o.paper_type_id = pp.paper_type_id
            LEFT JOIN publishing.order_statuses os ON o.status_id = os.status_id
            WHERE o.order_id IN (SELECT order_id FROM publishing.order_authors WHERE author_id = ?)
              AND o.is_deleted = false
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, authorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ==================== БИЗНЕС-ОПЕРАЦИИ ====================

    @Override
    public boolean payOrder(Long orderId, Long clientId) {
        try (Connection conn = DatabaseManager.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Получаем сумму и проверяем статус NEW
                BigDecimal totalCost;
                int statusId;
                try (PreparedStatement stmt = conn.prepareStatement("SELECT total_cost, status_id FROM publishing.orders WHERE order_id = ? FOR UPDATE")) {
                    stmt.setLong(1, orderId);
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        totalCost = rs.getBigDecimal("total_cost");
                        statusId = rs.getInt("status_id");
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
                if (statusId != 1) { // не NEW
                    conn.rollback();
                    return false;
                }

                // 2. Проверяем баланс клиента
                BigDecimal balance;
                try (PreparedStatement stmt = conn.prepareStatement("SELECT balance FROM publishing.client_balances WHERE client_id = ? FOR UPDATE")) {
                    stmt.setLong(1, clientId);
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) balance = rs.getBigDecimal("balance");
                    else {
                        conn.rollback();
                        return false;
                    }
                }
                if (balance.compareTo(totalCost) < 0) {
                    conn.rollback();
                    return false;
                }

                // 3. Списываем баланс
                try (PreparedStatement stmt = conn.prepareStatement("UPDATE publishing.client_balances SET balance = balance - ? WHERE client_id = ?")) {
                    stmt.setBigDecimal(1, totalCost);
                    stmt.setLong(2, clientId);
                    stmt.executeUpdate();
                }

                // 4. Создаём платёж
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO publishing.payments (order_id, amount, payment_type, payment_status) VALUES (?, ?, 'BALANCE', 'COMPLETED')")) {
                    stmt.setLong(1, orderId);
                    stmt.setBigDecimal(2, totalCost);
                    stmt.executeUpdate();
                }

                // 5. Меняем статус на PAID (7)
                try (PreparedStatement stmt = conn.prepareStatement("UPDATE publishing.orders SET status_id = 7 WHERE order_id = ?")) {
                    stmt.setLong(1, orderId);
                    stmt.executeUpdate();
                }

                // 6. Начисляем 10% авторам
                try (PreparedStatement stmtAuth = conn.prepareStatement("SELECT author_id FROM publishing.order_authors WHERE order_id = ?")) {
                    stmtAuth.setLong(1, orderId);
                    ResultSet rsAuth = stmtAuth.executeQuery();
                    while (rsAuth.next()) {
                        long authorIdLocal = rsAuth.getLong("author_id");
                        BigDecimal authorShare = totalCost.multiply(BigDecimal.valueOf(0.1));
                        try (PreparedStatement stmtBal = conn.prepareStatement(
                                "UPDATE publishing.author_balances SET balance = balance + ? WHERE author_id = ?")) {
                            stmtBal.setBigDecimal(1, authorShare);
                            stmtBal.setLong(2, authorIdLocal);
                            stmtBal.executeUpdate();
                        }
                        // Запись в author_earnings
                        try (PreparedStatement stmtEarn = conn.prepareStatement(
                                "INSERT INTO publishing.author_earnings (order_id, author_id, amount, status) VALUES (?, ?, ?, 'PAID')")) {
                            stmtEarn.setLong(1, orderId);
                            stmtEarn.setLong(2, authorIdLocal);
                            stmtEarn.setBigDecimal(3, authorShare);
                            stmtEarn.executeUpdate();
                        }
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean changeStatus(Long orderId, String newStatusCode, Long userId) {
        String sql = "UPDATE publishing.orders SET status_id = (SELECT status_id FROM publishing.order_statuses WHERE status_code = ?), updated_at = NOW() WHERE order_id = ? AND is_deleted = false";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatusCode);
            stmt.setLong(2, orderId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean assignAuthorToOrder(Long orderId, Long authorId) {
        try (Connection conn = DatabaseManager.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Проверяем статус NEW и отсутствие авторов
                int statusId;
                try (PreparedStatement stmt = conn.prepareStatement("SELECT status_id FROM publishing.orders WHERE order_id = ? FOR UPDATE")) {
                    stmt.setLong(1, orderId);
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) statusId = rs.getInt("status_id");
                    else {
                        conn.rollback();
                        return false;
                    }
                }
                if (statusId != 1) {
                    conn.rollback();
                    return false;
                }
                try (PreparedStatement stmt = conn.prepareStatement("SELECT 1 FROM publishing.order_authors WHERE order_id = ?")) {
                    stmt.setLong(1, orderId);
                    if (stmt.executeQuery().next()) {
                        conn.rollback();
                        return false;
                    }
                }

                // Добавляем автора и меняем статус на IN_PROGRESS (2)
                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO publishing.order_authors (order_id, author_id) VALUES (?, ?)")) {
                    stmt.setLong(1, orderId);
                    stmt.setLong(2, authorId);
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = conn.prepareStatement("UPDATE publishing.orders SET status_id = 2 WHERE order_id = ?")) {
                    stmt.setLong(1, orderId);
                    stmt.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Order> findAvailableForAuthor() {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, 
                   COALESCE(c.full_name, c.company_name) as client_name,
                   pt.type_name as product_type_name, 
                   pp.paper_name,
                   os.status_code as order_status
            FROM publishing.orders o
            LEFT JOIN publishing.clients c ON o.client_id = c.client_id
            LEFT JOIN publishing.product_types pt ON o.product_type_id = pt.product_type_id
            LEFT JOIN publishing.paper_types pp ON o.paper_type_id = pp.paper_type_id
            LEFT JOIN publishing.order_statuses os ON o.status_id = os.status_id
            WHERE o.status_id = 1 
              AND NOT EXISTS (SELECT 1 FROM publishing.order_authors WHERE order_id = o.order_id)
              AND o.is_deleted = false
            ORDER BY o.order_date DESC
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ==================== ВСПОМОГАТЕЛЬНЫЕ ====================

    private String generateOrderNumber(Connection conn) throws SQLException {
        String year = String.valueOf(LocalDate.now().getYear());
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(order_number FROM '-([0-9]+)$') AS INTEGER)), 0) + 1 FROM publishing.orders WHERE order_number LIKE ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "ORD-" + year + "-%");
            ResultSet rs = stmt.executeQuery();
            rs.next();
            int nextNum = rs.getInt(1);
            return String.format("ORD-%s-%05d", year, nextNum);
        }
    }

    private Order mapResultSet(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getLong("order_id"));
        order.setOrderNumber(rs.getString("order_number"));
        order.setTitle(rs.getString("title"));
        order.setClientId(rs.getLong("client_id"));
        order.setClientName(rs.getString("client_name"));
        order.setProductTypeId(rs.getLong("product_type_id"));
        order.setProductTypeName(rs.getString("product_type_name"));
        order.setPaperTypeId(rs.getLong("paper_type_id"));
        order.setPaperName(rs.getString("paper_name"));
        order.setFormat(rs.getString("format"));
        order.setPageCount(rs.getInt("page_count"));
        order.setCirculation(rs.getInt("circulation"));
        order.setColorType(rs.getString("color_type"));
        order.setOrderDate(rs.getDate("order_date").toLocalDate());
        order.setDeadlineDate(rs.getDate("deadline_date").toLocalDate());
        Date completion = rs.getDate("completion_date");
        if (completion != null) order.setCompletionDate(completion.toLocalDate());
        order.setOrderStatus(rs.getString("order_status"));
        order.setUnitPriceSnap(rs.getBigDecimal("unit_price_snap"));
        order.setPaperPriceSnap(rs.getBigDecimal("paper_price_snap"));
        order.setTotalCost(rs.getBigDecimal("total_cost"));
        order.setNotes(rs.getString("notes"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) order.setCreatedAt(created.toLocalDateTime());
        order.setCreatedBy(rs.getString("created_by"));
        return order;
    }
}