package velopoint.view;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

public class Dashboard extends JFrame {
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Велосипед", "₸ / час", "Доступен", "Передачи"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
        @Override public Class<?> getColumnClass(int col) {
            if (col == 0 || col == 2 || col == 4) return Integer.class;
            if (col == 3) return Boolean.class;
            return String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel total = AppStyle.label("—", 26, true);
    private final JLabel free = AppStyle.label("—", 26, true);
    private final JLabel rented = AppStyle.label("—", 26, true);
    private final JLabel status = AppStyle.label("Готово к работе", 12, false);
    private final JTextField search = new JTextField();
    private final CardLayout navigation = new CardLayout();
    private final JPanel pages = new JPanel(navigation);
    private Controller controller;

    public Dashboard() {
        super("VELOPOINT — управление прокатом велосипедов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1140, 720);
        setMinimumSize(new Dimension(900, 610));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppStyle.BG);

        JPanel side = AppStyle.panel(new BorderLayout(), AppStyle.SURFACE, 22);
        side.setPreferredSize(new Dimension(215, 0));
        JPanel nav = AppStyle.panel(new GridLayout(0, 1, 0, 14), AppStyle.SURFACE, 0);
        JLabel logo = AppStyle.label("VELOPOINT", 23, true);
        logo.setForeground(AppStyle.ACCENT);
        nav.add(logo);
        nav.add(AppStyle.label("BICYCLE RENTAL", 11, false));
        JButton bikesButton = AppStyle.button("Велосипеды", true);
        JButton componentsButton = AppStyle.button("Компоненты", false);
        JButton registerButton = AppStyle.button("Регистрация", false);
        JButton historyButton = AppStyle.button("История аренд", false);
        nav.add(bikesButton);
        nav.add(componentsButton);
        nav.add(registerButton);
        nav.add(historyButton);
        side.add(nav, BorderLayout.NORTH);
        JLabel db = AppStyle.label("MYSQL · bicycle_rental", 11, false);
        db.setForeground(AppStyle.MUTED);
        side.add(db, BorderLayout.SOUTH);
        add(side, BorderLayout.WEST);

        pages.setBackground(AppStyle.BG);
        pages.setBorder(new EmptyBorder(25, 25, 25, 25));
        pages.add(bicyclePage(), "bikes");
        pages.add(new ComponentsPanel(), "components");
        add(pages, BorderLayout.CENTER);
        bikesButton.addActionListener(e -> { navigation.show(pages, "bikes"); controller.load(); });
        componentsButton.addActionListener(e -> navigation.show(pages, "components"));
        registerButton.addActionListener(e -> controller.register());
        historyButton.addActionListener(e -> controller.showHistory());
        navigation.show(pages, "bikes");
        controller.load();
    }

    private JPanel bicyclePage() {
        JPanel body = AppStyle.panel(new BorderLayout(0, 19), AppStyle.BG, 0);
        JPanel top = AppStyle.panel(new BorderLayout(0, 15), AppStyle.BG, 0);
        top.add(AppStyle.label("Управление велосипедами", 26, true), BorderLayout.NORTH);
        JPanel metrics = AppStyle.panel(new GridLayout(1, 3, 12, 0), AppStyle.BG, 0);
        metrics.add(AppStyle.card("Всего велосипедов", total));
        metrics.add(AppStyle.card("Свободно", free));
        metrics.add(AppStyle.card("В аренде", rented));
        top.add(metrics, BorderLayout.CENTER);
        body.add(top, BorderLayout.NORTH);

        JPanel content = AppStyle.panel(new BorderLayout(0, 14), AppStyle.SURFACE, 18);
        JPanel toolbar = AppStyle.panel(new BorderLayout(0, 10), AppStyle.SURFACE, 0);
        JPanel actions = AppStyle.panel(new FlowLayout(FlowLayout.LEFT, 7, 0), AppStyle.SURFACE, 0);
        JButton add = AppStyle.button("+ Добавить", true);
        JButton edit = AppStyle.button("Изменить", false);
        JButton del = AppStyle.button("Удалить", false);
        JButton refresh = AppStyle.button("Обновить", false);
        JButton rent = AppStyle.button("Арендовать", true);
        JButton back = AppStyle.button("Вернуть", false);
        actions.add(add); actions.add(edit); actions.add(del);
        actions.add(refresh); actions.add(rent); actions.add(back);
        toolbar.add(actions, BorderLayout.NORTH);
        AppStyle.textField(search);
        search.setToolTipText("Поиск по названию велосипеда");
        JPanel searchRow = AppStyle.panel(new BorderLayout(), AppStyle.SURFACE, 0);
        searchRow.add(AppStyle.label("Поиск по названию:  ", 13, false), BorderLayout.WEST);
        searchRow.add(search, BorderLayout.CENTER);
        toolbar.add(searchRow, BorderLayout.SOUTH);
        content.add(toolbar, BorderLayout.NORTH);

        AppStyle.table(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i : new int[]{0, 2, 4}) table.getColumnModel().getColumn(i).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                            boolean selected, boolean focused, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t,
                        Boolean.TRUE.equals(value) ? "● Свободен" : "● В аренде",
                        selected, focused, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setForeground(selected ? AppStyle.TEXT : Boolean.TRUE.equals(value)
                        ? AppStyle.ACCENT : new Color(245, 165, 114));
                return label;
            }
        });
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filter() {
                String q = search.getText().trim();
                sorter.setRowFilter(q.isEmpty() ? null :
                        RowFilter.regexFilter("(?i)" + Pattern.quote(q), 1));
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });
        content.add(AppStyle.scroll(table), BorderLayout.CENTER);
        body.add(content, BorderLayout.CENTER);
        status.setForeground(AppStyle.MUTED);
        body.add(status, BorderLayout.SOUTH);

        controller = new Controller(this, table, model, total, free, rented, status);
        add.addActionListener(e -> controller.add());
        edit.addActionListener(e -> controller.edit());
        del.addActionListener(e -> controller.delete());
        refresh.addActionListener(e -> controller.load());
        rent.addActionListener(e -> controller.rent());
        back.addActionListener(e -> controller.returnBike());
        return body;
    }
}
