package org.example.demo.Repository;

import org.example.demo.DB.DBHandler;
import org.example.demo.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Репозиторий пользователей.
 */
public class UserRepository {

    public DBHandler dbHandler;

    public UserRepository(DBHandler dbHandler) {
        this.dbHandler = dbHandler;
    }

    public User findByLogin(String login) throws SQLException {
        String query = """
                SELECT u.user_id,
                       u.login,
                       u.last_name,
                       u.first_name,
                       u.middle_name,
                       r.role_name
                FROM users u
                JOIN roles r ON r.role_id = u.role_id
                WHERE u.login = ?
                """;

        try (PreparedStatement ps = DBHandler.Update(query)) {
            ps.setString(1, login.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("login"),
                        rs.getString("last_name"),
                        rs.getString("first_name"),
                        rs.getString("middle_name"),
                        rs.getString("role_name"));
            }
        }
    }
}
