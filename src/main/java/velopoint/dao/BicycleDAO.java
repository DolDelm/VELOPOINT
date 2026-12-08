package velopoint.dao;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BicycleDAO {
    // Те же SQL-операции, что использовались в исходном Main.java.
    public List<Object[]> getAll() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT id, name, price_per_hour, available, gear_count FROM bicycles ORDER BY id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement st = c.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[] {rs.getInt("id"), rs.getString("name"),
                    rs.getInt("price_per_hour"), rs.getBoolean("available"), rs.getInt("gear_count")});
            }
        }
        return rows;
    }

    public void add(String name, int price, int gears) throws SQLException {
        String sql = "INSERT INTO bicycles (name, price_per_hour, available, gear_count) VALUES (?, ?, TRUE, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement st = c.prepareStatement(sql)) {
            st.setString(1, name);
            st.setInt(2, price);
            st.setInt(3, gears);
            st.executeUpdate();
        }
    }

    public boolean update(int id, String name, int price) throws SQLException {
        String sql = "UPDATE bicycles SET name = ?, price_per_hour = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement st = c.prepareStatement(sql)) {
            st.setString(1, name);
            st.setInt(2, price);
            st.setInt(3, id);
            return st.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM bicycles WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement st = c.prepareStatement(sql)) {
            st.setInt(1, id);
            return st.executeUpdate() == 1;
        }
    }

    public List<Object[]> history(String login) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT r.id, b.name, r.hours, r.cost, r.status " +
                "FROM rentals r JOIN bicycles b ON b.id = r.bicycle_id " +
                "WHERE r.customer_login = ? ORDER BY r.id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement st = c.prepareStatement(sql)) {
            st.setString(1, login);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getInt(3),
                            rs.getInt(4), rs.getString(5)});
                }
            }
        }
        return rows;
    }

    // Стратегия рассчитывает стоимость, которая сохраняется в rentals.cost.
    public void rent(int id, String login, int hours) throws SQLException {
        rent(id, login, hours, new StandardPricing());
    }

    public void rent(int id, String login, int hours, PricingStrategy pricing) throws SQLException {
        if (login == null || login.isBlank() || hours <= 0 || pricing == null)
            throw new SQLException("Нужны логин, положительное количество часов и тариф.");
        String lock = "SELECT price_per_hour FROM bicycles WHERE id = ? AND available = TRUE FOR UPDATE";
        String update = "UPDATE bicycles SET available = FALSE WHERE id = ? AND available = TRUE";
        String insert = "INSERT INTO rentals (customer_login, bicycle_id, hours, cost, status) " +
                        "VALUES (?, ?, ?, ?, 'Активна')";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int price;
                try (PreparedStatement st = c.prepareStatement(lock)) {
                    st.setInt(1, id);
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Велосипед уже занят или не найден.");
                        price = rs.getInt(1);
                    }
                }
                int cost;
                try {
                    cost = pricing.calculate(price, hours);
                } catch (ArithmeticException | IllegalArgumentException e) {
                    throw new SQLException("Ошибка расчёта стоимости: " + e.getMessage(), e);
                }
                try (PreparedStatement st = c.prepareStatement(update)) {
                    st.setInt(1, id);
                    if (st.executeUpdate() != 1) throw new SQLException("Велосипед уже занят.");
                }
                try (PreparedStatement st = c.prepareStatement(insert)) {
                    st.setString(1, login);
                    st.setInt(2, id);
                    st.setInt(3, hours);
                    st.setInt(4, cost);
                    if (st.executeUpdate() != 1) throw new SQLException("Аренда не была создана.");
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void returnBike(int id, String login) throws SQLException {
        String select = "SELECT id FROM rentals WHERE bicycle_id = ? AND customer_login = ? " +
                        "AND status = 'Активна' FOR UPDATE";
        String endRental = "UPDATE rentals SET status = 'Завершена' WHERE id = ?";
        String free = "UPDATE bicycles SET available = TRUE WHERE id = ?";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int rentalId;
                try (PreparedStatement st = c.prepareStatement(select)) {
                    st.setInt(1, id);
                    st.setString(2, login);
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Активная аренда не найдена.");
                        rentalId = rs.getInt(1);
                    }
                }
                try (PreparedStatement st = c.prepareStatement(endRental)) {
                    st.setInt(1, rentalId);
                    if (st.executeUpdate() != 1) throw new SQLException("Аренда не найдена.");
                }
                try (PreparedStatement st = c.prepareStatement(free)) {
                    st.setInt(1, id);
                    if (st.executeUpdate() != 1) throw new SQLException("Велосипед не найден.");
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
