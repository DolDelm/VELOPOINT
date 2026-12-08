package velopoint.controller;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class Controller {
    private final BicycleDAO dao = new BicycleDAO();
    private int loadGeneration = 0;
    private final JFrame parent;
    private final JTable table;
    private final DefaultTableModel model;
    private final JLabel total, available, rented, status;

    public Controller(JFrame parent, JTable table, DefaultTableModel model,
                      JLabel total, JLabel available, JLabel rented, JLabel status) {
        this.parent = parent;
        this.table = table;
        this.model = model;
        this.total = total;
        this.available = available;
        this.rented = rented;
        this.status = status;
    }

    public void load() {
        int generation = ++loadGeneration;
        status.setText("Загрузка из MySQL в отдельном потоке...");
        new Thread(new BicycleLoader(dao, rows -> {
            if (generation != loadGeneration) return;
            model.setRowCount(0);
            int free = 0;
            for (Object[] row : rows) {
                model.addRow(row);
                if (Boolean.TRUE.equals(row[3])) free++;
            }
            total.setText(String.valueOf(rows.size()));
            available.setText(String.valueOf(free));
            rented.setText(String.valueOf(rows.size() - free));
            status.setText("Данные MySQL загружены: " + rows.size() + " записей");
        }, e -> {
            if (generation == loadGeneration) error("Не удалось загрузить велосипеды", e);
        }), "BicycleLoader").start();
    }

    private int selectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(parent, "Сначала выбери велосипед в таблице.");
            return -1;
        }
        return table.convertRowIndexToModel(viewRow);
    }

    public void add() { editForm(false); }
    public void edit() { editForm(true); }

    private void editForm(boolean editing) {
        int row = editing ? selectedRow() : -1;
        if (editing && row < 0) return;
        JTextField name = new JTextField(editing ? String.valueOf(model.getValueAt(row, 1)) : "");
        JTextField price = new JTextField(editing ? String.valueOf(model.getValueAt(row, 2)) : "");
        JTextField gears = new JTextField(editing ? String.valueOf(model.getValueAt(row, 4)) : "0");
        AppStyle.textField(name); AppStyle.textField(price); AppStyle.textField(gears);
        gears.setEnabled(!editing);
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 5));
        form.add(new JLabel("Название")); form.add(name);
        form.add(new JLabel("Цена за час (₸)")); form.add(price);
        form.add(new JLabel("Передачи")); form.add(gears);
        while (true) {
            int choice = JOptionPane.showConfirmDialog(parent, form,
                    editing ? "Изменить велосипед" : "Добавить велосипед",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) return;
            try {
                String n = name.getText().trim();
                int p = Integer.parseInt(price.getText().trim());
                int g = Integer.parseInt(gears.getText().trim());
                if (n.isEmpty() || p <= 0 || g < 0)
                    throw new IllegalArgumentException("Название обязательно, цена > 0, передачи >= 0.");
                if (editing) {
                    int id = (int) model.getValueAt(row, 0);
                    if (!dao.update(id, n, p)) throw new SQLException("Велосипед не найден.");
                } else dao.add(n, p, g);
                load();
                return;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(parent, "Цена и передачи должны быть целыми числами.");
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(parent, e.getMessage());
            } catch (SQLException e) { error("Ошибка сохранения", e); return; }
        }
    }

    public void delete() {
        int row = selectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(parent, "Удалить велосипед №" + id + "?",
                "Подтверждение", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            if (!dao.delete(id)) throw new SQLException("Велосипед не найден.");
            load();
        } catch (SQLException e) { error("Не удалось удалить (возможно, есть история аренды)", e); }
    }

    public void rent() { changeRental(true); }
    public void returnBike() { changeRental(false); }

    private void changeRental(boolean renting) {
        int row = selectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        String login = JOptionPane.showInputDialog(parent, "Логин зарегистрированного клиента:");
        if (login == null) return;
        login = login.trim();
        if (login.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Логин не может быть пустым.");
            return;
        }
        try {
            if (renting) {
                String value = JOptionPane.showInputDialog(parent, "Количество часов:");
                if (value == null) return;
                int hours = Integer.parseInt(value.trim());
                if (hours <= 0) throw new IllegalArgumentException("Часы должны быть больше 0.");
                Object[] options = {"Стандарт", "Льготный (-10%)"};
                Object chosen = JOptionPane.showInputDialog(parent,
                        "Выберите тариф:", "Тариф аренды",
                        JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                if (chosen == null) return;
                PricingStrategy strategy = options[1].equals(chosen)
                        ? new DiscountPricing() : new StandardPricing();
                dao.rent(id, login, hours, strategy);
            } else dao.returnBike(id, login);
            load();
            JOptionPane.showMessageDialog(parent, renting ? "Аренда оформлена." : "Возврат выполнен.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent, "Введите целое количество часов.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage());
        } catch (SQLException e) { error("Ошибка аренды/возврата", e); }
    }

    public void register() {
        JTextField login = new JTextField();
        JPasswordField password = new JPasswordField();
        AppStyle.textField(login);
        AppStyle.textField(password);
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 6));
        form.add(new JLabel("Логин нового клиента:"));
        form.add(login);
        form.add(new JLabel("Пароль:"));
        form.add(password);
        if (JOptionPane.showConfirmDialog(parent, form, "Регистрация клиента",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        boolean registered = new AuthService().registerCustomer(login.getText(),
                new String(password.getPassword()));
        JOptionPane.showMessageDialog(parent, registered
                ? "Клиент зарегистрирован. Теперь можно оформить аренду."
                : "Регистрация не выполнена: проверьте логин, пароль и подключение к MySQL.");
    }

    public void showHistory() {
        String login = JOptionPane.showInputDialog(parent, "Логин клиента для истории:");
        if (login == null) return;
        if (login.trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Введите логин клиента.");
            return;
        }
        try {
            List<Object[]> rows = dao.history(login.trim());
            DefaultTableModel historyModel = new DefaultTableModel(
                    new Object[]{"ID", "Велосипед", "Часов", "Стоимость", "Статус"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            for (Object[] row : rows) historyModel.addRow(row);
            JTable historyTable = new JTable(historyModel);
            AppStyle.table(historyTable);
            JScrollPane scroll = AppStyle.scroll(historyTable);
            scroll.setPreferredSize(new Dimension(720, 280));
            JOptionPane.showMessageDialog(parent, scroll,
                    "История аренды: " + login + " (" + rows.size() + ")",
                    JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException e) {
            error("Не удалось показать историю", e);
        }
    }

    private void error(String message, Exception e) {
        status.setText("Ошибка БД");
        JOptionPane.showMessageDialog(parent, message + ":\n" + e.getMessage(),
                "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
