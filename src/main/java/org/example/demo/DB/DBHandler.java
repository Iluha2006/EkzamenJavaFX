package org.example.demo.DB;

import java.sql.*;


public final class DBHandler {

    private static Connection connection;

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        String url = "jdbc:postgresql://localhost:5432/ClothesShop";
        String user = "postgres";
        String pass = "12345";

        try {
            connection = DriverManager.getConnection(url, user, pass);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static PreparedStatement Update(String q) throws SQLException {
        return connection.prepareStatement(q);
    }

    public static Connection getConnection() {
        return connection;
    }
}
