package velopoint;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

import java.util.Scanner;

public class ConsoleMain {
    private static Scanner scanner;

    public static void main(String[] args) {
        scanner = new Scanner(System.in);

        AuthService authService = new AuthService();
        Station station = new Station("Центральная станция");
        RentalService rentalService = new RentalService(station);

        try {
            station.loadBicycles();
        } catch (java.sql.SQLException e) {
            System.out.println("Нет подключения к MySQL: " + e.getMessage());
            System.out.println("Проверьте сервер, пароль в DBConnection.java и database.sql");
            return;
        }

        boolean running = true;
        while (running) {
            System.out.println("\n--- Система проката велосипедов ---");
            System.out.println("1. Регистрация");
            System.out.println("2. Авторизация");
            System.out.println("3. Выход");
            int choice = readInteger("Выберите пункт: ");

            if (choice == 1) {
                register(authService);
            } else if (choice == 2) {
                Customer customer = authenticate(authService);
                if (customer != null) {
                    runCustomerMenu(customer, station, rentalService);
                }
            } else if (choice == 3) {
                running = false;
                System.out.println("Программа завершена.");
            } else {
                System.out.println("Такого пункта меню нет.");
            }
        }

        scanner.close();
    }

    private static void register(AuthService authService) {
        System.out.println("\n--- Регистрация ---");
        String login = readText("Введите логин: ");
        String password = readText("Введите пароль: ");

        if (authService.registerCustomer(login, password)) {
            System.out.println("Регистрация прошла успешно.");
        } else {
            System.out.println("Не удалось зарегистрироваться. Проверьте данные: логин должен быть уникальным и непустым.");
        }
    }

    private static Customer authenticate(AuthService authService) {
        while (true) {
            System.out.println("\n--- Авторизация ---");
            String login = readText("Введите логин: ");
            String password = readText("Введите пароль: ");
            Customer customer = authService.authenticate(login, password);

            if (customer != null) {
                System.out.println("Вход выполнен. Здравствуйте, " + customer.getLogin() + "!");
                return customer;
            }

            System.out.println("Неверный логин или пароль.");
            String answer = readText("Попробовать снова? (д/н): ");
            if (!answer.equalsIgnoreCase("д")) {
                return null;
            }
        }
    }

    private static void runCustomerMenu(Customer customer, Station station, RentalService rentalService) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- Главное меню ---");
            System.out.println("1. Посмотреть доступные велосипеды");
            System.out.println("2. Арендовать велосипед");
            System.out.println("3. Вернуть велосипед");
            System.out.println("4. Посмотреть историю аренды");
            System.out.println("5. Выйти из аккаунта");
            System.out.println("6. Добавить велосипед (Create)");
            System.out.println("7. Изменить велосипед (Update)");
            System.out.println("8. Удалить велосипед (Delete)");
            int choice = readInteger("Выберите пункт: ");

            if (choice == 1) {
                showAvailableBicycles(station);
            } else if (choice == 2) {
                rentBicycle(customer, station, rentalService);
            } else if (choice == 3) {
                returnBicycle(customer, rentalService);
            } else if (choice == 4) {
                rentalService.printRentalHistory(customer);
            } else if (choice == 6) {
                addBicycle(station);
            } else if (choice == 7) {
                updateBicycle(station);
            } else if (choice == 8) {
                deleteBicycle(station);
            } else if (choice == 5) {
                loggedIn = false;
                System.out.println("Вы вышли из аккаунта.");
            } else {
                System.out.println("Такого пункта меню нет.");
            }
        }
    }

    private static void showAvailableBicycles(Station station) {
        System.out.println("\n--- Доступные велосипеды ---");
        boolean found = false;
        for (int i = 0; i < station.getBicycleCount(); i++) {
            Bicycle bicycle = station.getBicycleAt(i);
            if (bicycle.isAvailable()) {
                System.out.println("ID: " + bicycle.getId()
                        + ", название: " + bicycle.getName()
                        + ", тип: " + bicycle.getType()
                        + ", цена за час: " + bicycle.getPricePerHour() + " тенге");
                found = true;
            }
        }
        if (!found) {
            System.out.println("Сейчас нет доступных велосипедов.");
        }
    }

    private static void rentBicycle(Customer customer, Station station, RentalService rentalService) {
        System.out.println("\n--- Аренда велосипеда ---");
        showAvailableBicycles(station);
        int bicycleId = readInteger("Введите ID велосипеда из списка выше: ");
        int hours = readInteger("Введите количество часов: ");
        try {
            Rental rental = rentalService.rentBicycle(customer, bicycleId, hours, scanner);
            if (rental == null) {
                System.out.println("Оплата не подтверждена. Аренда не создана.");
            } else {
                System.out.println("Аренда оформлена. Номер аренды: " + rental.getId());
            }
        } catch (RentalException exception) {
            System.out.println("Ошибка аренды: " + exception.getMessage());
        }
    }

    private static void returnBicycle(Customer customer, RentalService rentalService) {
        System.out.println("\n--- Возврат велосипеда ---");
        int rentalId = readInteger("Введите номер аренды: ");
        try {
            rentalService.returnBicycle(customer, rentalId);
            System.out.println("Велосипед успешно возвращён.");
        } catch (RentalException exception) {
            System.out.println("Ошибка возврата: " + exception.getMessage());
        }
    }

    private static void addBicycle(Station station) {
        String name = readText("Название: ");
        int price = readInteger("Цена за час: ");
        int gears = readInteger("Количество передач (0 — обычный): ");
        if (name.isEmpty() || price <= 0 || gears < 0) {
            System.out.println("Некорректные данные.");
            return;
        }
        String sql = "INSERT INTO bicycles (name, price_per_hour, available, gear_count) VALUES (?, ?, TRUE, ?)";
        try (java.sql.Connection c = DBConnection.getConnection();
             java.sql.PreparedStatement st = c.prepareStatement(sql)) {
            st.setString(1, name);
            st.setInt(2, price);
            st.setInt(3, gears);
            st.executeUpdate();
            station.loadBicycles();
            System.out.println("Велосипед добавлен.");
        } catch (java.sql.SQLException e) {
            System.out.println("Ошибка базы данных: " + e.getMessage());
        }
    }

    private static void updateBicycle(Station station) {
        int id = readInteger("ID велосипеда: ");
        String name = readText("Новое название: ");
        int price = readInteger("Новая цена за час: ");
        if (name.isEmpty() || price <= 0) {
            System.out.println("Некорректные данные.");
            return;
        }
        String sql = "UPDATE bicycles SET name = ?, price_per_hour = ? WHERE id = ?";
        try (java.sql.Connection c = DBConnection.getConnection();
             java.sql.PreparedStatement st = c.prepareStatement(sql)) {
            st.setString(1, name);
            st.setInt(2, price);
            st.setInt(3, id);
            System.out.println(st.executeUpdate() == 1 ? "Велосипед изменён." : "Велосипед не найден.");
            station.loadBicycles();
        } catch (java.sql.SQLException e) {
            System.out.println("Ошибка базы данных: " + e.getMessage());
        }
    }

    private static void deleteBicycle(Station station) {
        int id = readInteger("ID велосипеда: ");
        String sql = "DELETE FROM bicycles WHERE id = ?";
        try (java.sql.Connection c = DBConnection.getConnection();
             java.sql.PreparedStatement st = c.prepareStatement(sql)) {
            st.setInt(1, id);
            System.out.println(st.executeUpdate() == 1 ? "Велосипед удалён." : "Велосипед не найден.");
            station.loadBicycles();
        } catch (java.sql.SQLException e) {
            System.out.println("Ошибка удаления (возможно, у велосипеда есть история аренды): " + e.getMessage());
        }
    }

    private static int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException exception) {
                System.out.println("Введите целое число.");
            }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
