package org.example.demo.Repository;

import org.example.demo.DB.DBHandler;
import org.example.demo.Product;
import org.example.demo.StockItem;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class ProductRepository {

    private final DBHandler dbHandler;

    public ProductRepository(DBHandler dbHandler) {
        this.dbHandler = dbHandler;
    }


    public List<Product> findAll() throws SQLException {

        String query = """
                SELECT p.product_id,
                       p.image_name,
                       p.product_name,
                       p.description,
                       p.composition,
                       p.price,
                       c.category_name,
                       sc.subcategory_name,
                       m.manufacturer_name,
                       si.quantity,
                       s.size_value
                FROM products p
                JOIN subcategories sc ON sc.subcategory_id = p.subcategory_id
                JOIN categories c ON c.category_id = sc.category_id
                JOIN manufacturers m ON m.manufacturer_id = p.manufacturer_id
                LEFT JOIN stock_items si ON si.product_id = p.product_id
                LEFT JOIN sizes s ON s.size_id = si.size_id
              
                """;

        Map<Integer, Product> uniqueProducts = new LinkedHashMap<>();

        try (PreparedStatement preparedStatement = DBHandler.Update(query);
             ResultSet rs = preparedStatement.executeQuery()) {

            while (rs.next()) {
                Product product = new Product(
                        rs.getInt("product_id"),
                        rs.getString("category_name"),
                        rs.getString("subcategory_name"),
                        rs.getString("manufacturer_name"),
                        rs.getString("image_name"),
                        rs.getString("product_name"),
                        rs.getString("description"),
                        rs.getString("composition"),
                        rs.getInt("price"),
                        rs.getInt("quantity"),
                        rs.getString("size_value"));

               uniqueProducts.putIfAbsent(product.getProductId(), product);

            }
        }

        return new ArrayList<>(uniqueProducts.values());



    }


    public Product findById(int productId) throws SQLException {
        String query = """
                SELECT p.product_id,
                       p.image_name,
                       p.product_name,
                       p.description,
                       p.composition,
                       p.price,
                       c.category_name,
                       sc.subcategory_name,
                       m.manufacturer_name,
                       COALESCE(SUM(si.quantity), 0) AS total_quantity,
                       STRING_AGG(DISTINCT s.size_value, ', ' ORDER BY s.size_value) AS available_sizes
                FROM products p
                JOIN subcategories sc ON sc.subcategory_id = p.subcategory_id
                JOIN categories c ON c.category_id = sc.category_id
                JOIN manufacturers m ON m.manufacturer_id = p.manufacturer_id
                LEFT JOIN stock_items si ON si.product_id = p.product_id
                LEFT JOIN sizes s ON s.size_id = si.size_id
                WHERE p.product_id = ?
                GROUP BY p.product_id, p.image_name, p.product_name, p.description,
                         p.composition, p.price, c.category_name, sc.subcategory_name, m.manufacturer_name
                """;

        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Product(
                            rs.getInt("product_id"),
                            rs.getString("category_name"),
                            rs.getString("subcategory_name"),
                            rs.getString("manufacturer_name"),
                            rs.getString("image_name"),
                            rs.getString("product_name"),
                            rs.getString("description"),
                            rs.getString("composition"),
                            rs.getInt("price"),
                            rs.getInt("total_quantity"),
                            rs.getString("available_sizes"));
                }
            }
        }
        return null;
    }


    public List<StockItem> findStockItemsByProductId(int productId) throws SQLException {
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
                WHERE p.product_id = ? AND si.quantity > 0
                ORDER BY s.size_value
                """;

        List<StockItem> items = new ArrayList<>();
        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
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
        }
        return items;
    }


}
