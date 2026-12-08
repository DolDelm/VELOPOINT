package velopoint.service;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

import java.sql.*;
import java.util.Scanner;

public class RentalService {
    private final Station station;

    public RentalService(Station station) { this.station = station; }

    public Rental rentBicycle(Customer customer, int bicycleId, int hours, Scanner scanner)
            throws RentalException {
        if (customer == null) throw new RentalException("Сначала войдите в аккаунт.");
        if (hours <= 0) throw new RentalException("Количество часов должно быть больше нуля.");
        Bicycle bicycle = station.findBicycle(bicycleId);
        if (bicycle == null) throw new RentalException("Велосипед с таким ID не найден.");
        if (!bicycle.isAvailable()) throw new RentalException("Этот велосипед уже арендован.");
        if (hours > Integer.MAX_VALUE / bicycle.getPricePerHour())
            throw new RentalException("Указано слишком большое количество часов.");

        Rental rental = new Rental(0, customer, bicycle, hours);
        if (!rental.getPayment().confirmPayment(scanner)) return null;

        String update = "UPDATE bicycles SET available = FALSE WHERE id = ? AND available = TRUE";
        String insert = "INSERT INTO rentals (customer_login, bicycle_id, hours, cost, status) VALUES (?, ?, ?, ?, 'Активна')";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement updateStatement = connection.prepareStatement(update);
                 PreparedStatement insertStatement = connection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                updateStatement.setInt(1, bicycleId);
                if (updateStatement.executeUpdate() != 1) throw new SQLException("Велосипед уже занят.");
                insertStatement.setString(1, customer.getLogin());
                insertStatement.setInt(2, bicycleId);
                insertStatement.setInt(3, hours);
                insertStatement.setInt(4, rental.getCost());
                insertStatement.executeUpdate();
                try (ResultSet ids = insertStatement.getGeneratedKeys()) {
                    if (!ids.next()) throw new SQLException("Не удалось получить номер аренды.");
                    int id = ids.getInt(1);
                    connection.commit();
                    bicycle.setAvailable(false);
                    Rental saved = new Rental(id, customer, bicycle, hours);
                    saved.activate();
                    return saved;
                }
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RentalException("Ошибка базы данных: " + e.getMessage());
        }
    }

    public void returnBicycle(Customer customer, int rentalId) throws RentalException {
        if (customer == null) throw new RentalException("Сначала войдите в аккаунт.");
        String select = "SELECT bicycle_id FROM rentals WHERE id = ? AND customer_login = ? AND status = 'Активна' FOR UPDATE";
        String updateRental = "UPDATE rentals SET status = 'Завершена' WHERE id = ?";
        String updateBicycle = "UPDATE bicycles SET available = TRUE WHERE id = ?";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int bicycleId;
                try (PreparedStatement statement = connection.prepareStatement(select)) {
                    statement.setInt(1, rentalId);
                    statement.setString(2, customer.getLogin());
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new RentalException("Активная аренда с таким номером не найдена или принадлежит другому пользователю.");
                        bicycleId = result.getInt(1);
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(updateRental)) {
                    statement.setInt(1, rentalId);
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(updateBicycle)) {
                    statement.setInt(1, bicycleId);
                    statement.executeUpdate();
                }
                connection.commit();
                Bicycle bicycle = station.findBicycle(bicycleId);
                if (bicycle != null) bicycle.setAvailable(true);
            } catch (SQLException | RentalException e) {
                connection.rollback();
                if (e instanceof RentalException) throw (RentalException) e;
                throw e;
            }
        } catch (SQLException e) {
            throw new RentalException("Ошибка базы данных: " + e.getMessage());
        }
    }

    public void printRentalHistory(Customer customer) {
        System.out.println("\n=== История аренды ===");
        String sql = "SELECT r.id, b.name, r.hours, r.cost, r.status FROM rentals r JOIN bicycles b ON r.bicycle_id = b.id WHERE r.customer_login = ? ORDER BY r.id";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getLogin());
            try (ResultSet result = statement.executeQuery()) {
                boolean found = false;
                while (result.next()) {
                    found = true;
                    System.out.println("Номер: " + result.getInt("id")
                            + ", велосипед: " + result.getString("name")
                            + ", часов: " + result.getInt("hours")
                            + ", стоимость: " + result.getInt("cost") + " тенге"
                            + ", статус: " + result.getString("status"));
                }
                if (!found) System.out.println("У вас пока нет аренд.");
            }
        } catch (SQLException e) {
            System.out.println("Ошибка получения истории: " + e.getMessage());
        }
    }
}
