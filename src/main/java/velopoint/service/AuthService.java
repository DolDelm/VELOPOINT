package velopoint.service;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

import java.sql.*;

public class AuthService {
    public boolean registerCustomer(String login, String password) {
        if (login == null || password == null || login.trim().isEmpty() || password.trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO customers (login, password) VALUES (?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login.trim());
            statement.setString(2, password.trim());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Ошибка регистрации: " + e.getMessage());
            return false;
        }
    }

    public Customer authenticate(String login, String password) {
        if (login == null || password == null) return null;
        String sql = "SELECT login, password FROM customers WHERE login = ? AND password = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login.trim());
            statement.setString(2, password.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) return new Customer(result.getString("login"), result.getString("password"));
            }
        } catch (SQLException e) {
            System.out.println("Ошибка авторизации: " + e.getMessage());
        }
        return null;
    }
}
