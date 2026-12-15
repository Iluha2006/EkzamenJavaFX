package org.example.demo.Repository;

import org.example.demo.DB.DBHandler;
import org.example.demo.Order;
import org.example.demo.OrderItem;
import org.example.demo.StockItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;


public class OrderRepository {

    private final DBHandler dbHandler;

    public OrderRepository(DBHandler dbHandler) {
        this.dbHandler = dbHandler;
    }


    public List<Order> findAll() throws SQLException {
        String query = """
                SELECT o.order_id,
                       o.user_id,
                       o.order_date,
                       CONCAT(u.last_name, ' ', u.first_name, ' ', COALESCE(u.middle_name, '')) AS client_full_name,
                       COALESCE((SELECT SUM(oi.quantity * oi.unit_price)
                                 FROM order_items oi
                                 WHERE oi.order_id = o.order_id), 0) AS total_amount,
                       (SELECT COUNT(*) FROM order_items oi WHERE oi.order_id = o.order_id) AS item_count
                FROM orders o
                JOIN users u ON u.user_id = o.user_id
                ORDER BY o.order_date DESC, o.order_id DESC
                """;

        List<Order> orders = new ArrayList<>();
        try (PreparedStatement ps = DBHandler.Update(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(readOrder(rs));
            }
        }
        return orders;
    }


    public Order findById(int orderId) throws SQLException {
        String query = """
                SELECT o.order_id,
                       o.user_id,
                       o.order_date,
                       CONCAT(u.last_name, ' ', u.first_name, ' ', COALESCE(u.middle_name, '')) AS client_full_name,
                       COALESCE((SELECT SUM(oi.quantity * oi.unit_price)
                                 FROM order_items oi
                                 WHERE oi.order_id = o.order_id), 0) AS total_amount,
                       (SELECT COUNT(*) FROM order_items oi WHERE oi.order_id = o.order_id) AS item_count
                FROM orders o
                JOIN users u ON u.user_id = o.user_id
                WHERE o.order_id = ?
                """;

        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? readOrder(rs) : null;
            }
        }
    }


    public List<OrderItem> findItems(int orderId) throws SQLException {
        String query = """
                SELECT oi.order_item_id,
                       oi.order_id,
                       oi.stock_item_id,
                       p.product_name,
                       m.manufacturer_name,
                       s.size_value,
                       oi.quantity,
                       oi.unit_price
                FROM order_items oi
                JOIN stock_items si ON si.stock_item_id = oi.stock_item_id
                JOIN products p ON p.product_id = si.product_id
                JOIN manufacturers m ON m.manufacturer_id = p.manufacturer_id
                JOIN sizes s ON s.size_id = si.size_id
                WHERE oi.order_id = ?
                ORDER BY p.product_name, s.size_value
                """;

        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(
                            rs.getInt("order_item_id"),
                            rs.getInt("order_id"),
                            rs.getInt("stock_item_id"),
                            rs.getString("product_name"),
                            rs.getString("manufacturer_name"),
                            rs.getString("size_value"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("unit_price")));
                }
            }
        }
        return items;
    }


    public int createOrder(int userId) throws SQLException {
        // В текущей БД у orders нет sequence/default для order_id, поэтому ID задаём вручную.
        int orderId = nextId("orders", "order_id");
        String query = """
                INSERT INTO orders (order_id, user_id, order_date)
                VALUES (?, ?, CURRENT_TIMESTAMP)
                """;
        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setInt(1, orderId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
        return orderId;
    }

    private static int nextId(String table, String column) throws SQLException {
        String query = "SELECT COALESCE(MAX(" + column + "), 0) + 1 FROM " + table;
        try (PreparedStatement ps = DBHandler.Update(query);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 1;
        }
    }


    public void updateDate(int orderId, Timestamp orderDate) throws SQLException {
        String query = "UPDATE orders SET order_date = ? WHERE order_id = ?";
        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setTimestamp(1, orderDate);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }


    public void addItem(int orderId, int stockItemId, int quantity, BigDecimal unitPrice) throws SQLException {
        // У order_items тоже нет автоинкремента — задаём ID вручную.
        int itemId = nextId("order_items", "order_item_id");
        String query = """
                INSERT INTO order_items (order_item_id, order_id, stock_item_id, quantity, unit_price)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setInt(1, itemId);
            ps.setInt(2, orderId);
            ps.setInt(3, stockItemId);
            ps.setInt(4, quantity);
            ps.setBigDecimal(5, unitPrice);
            ps.executeUpdate();
        }
    }


    public void removeItem(int orderItemId) throws SQLException {
        String query = "DELETE FROM order_items WHERE order_item_id = ?";
        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setInt(1, orderItemId);
            ps.executeUpdate();
        }
    }

    /**
     * Удаляет позицию товара (по складской позиции) из указанного заказа.
     */
    public void removeItemByOrderAndStock(int orderId, int stockItemId) throws SQLException {
        String query = "DELETE FROM order_items WHERE order_id = ? AND stock_item_id = ?";
        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setInt(1, orderId);
            ps.setInt(2, stockItemId);
            ps.executeUpdate();
        }
    }

    /**
     * Удаляет заказ вместе со всеми его позициями.
     * Позиции удаляются в той же транзакции, чтобы не осталось «висячих» строк.
     */
    public void deleteOrder(int orderId) throws SQLException {
        Connection connection = DBHandler.getConnection();
        boolean oldAutoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM order_items WHERE order_id = ?")) {
                ps.setInt(1, orderId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM orders WHERE order_id = ?")) {
                ps.setInt(1, orderId);
                int deleted = ps.executeUpdate();
                if (deleted == 0) {
                    connection.rollback();
                    throw new SQLException("Заказ № " + orderId + " не найден");
                }
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    /**
     * Находит последний заказ пользователя (без создания нового).
     */
    public Integer findLatestOrderIdForUser(int userId) throws SQLException {
        String query = """
                SELECT order_id
                FROM orders
                WHERE user_id = ?
                ORDER BY order_date DESC, order_id DESC
                LIMIT 1
                """;
        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("order_id");
                }
            }
        }
        return null;
    }


    public List<StockItem> findStockItems() throws SQLException {
        String query = """
                SELECT si.stock_item_id,
                       p.product_name,
                       m.manufacturer_name,
                       s.size_value,
                       p.price,
                       si.quantity
                FROM stock_items si
                JOIN products p ON p.product_id = si.product_id
                JOIN manufacturers m ON m.manufacturer_id = p.manufacturer_id
                JOIN sizes s ON s.size_id = si.size_id
                WHERE si.quantity > 0
                ORDER BY p.product_name, s.size_value
                """;

        List<StockItem> items = new ArrayList<>();
        try (PreparedStatement ps = DBHandler.Update(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(new StockItem(
                        rs.getInt("stock_item_id"),
                        rs.getString("product_name"),
                        rs.getString("manufacturer_name"),
                        rs.getString("size_value"),
                        rs.getBigDecimal("price"),
                        rs.getInt("quantity")));
            }
        }
        return items;
    }

    /**
     * Возвращает последний заказ пользователя или создаёт новый, если заказов ещё нет.
     * Используется при добавлении товара из карточки детализации.
     */
    public int findOrCreateOpenOrderForUser(int userId) throws SQLException {
        String findQuery = """
                SELECT order_id
                FROM orders
                WHERE user_id = ?
                ORDER BY order_date DESC, order_id DESC
                LIMIT 1
                """;
        try (PreparedStatement ps = DBHandler.Update(findQuery)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("order_id");
                }
            }
        }
        return createOrder(userId);
    }

    private static Order readOrder(ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("order_date");
        return new Order(
                rs.getInt("order_id"),
                rs.getInt("user_id"),
                timestamp == null ? null : timestamp.toLocalDateTime(),
                rs.getString("client_full_name"),
                rs.getBigDecimal("total_amount"),
                rs.getInt("item_count"));
    }
}
