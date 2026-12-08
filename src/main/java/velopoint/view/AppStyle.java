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
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class AppStyle {
    public static final Color BG = new Color(15, 21, 32);
    public static final Color SURFACE = new Color(25, 33, 47);
    public static final Color PANEL = new Color(31, 42, 58);
    public static final Color TEXT = new Color(240, 246, 252);
    public static final Color MUTED = new Color(149, 163, 182);
    public static final Color ACCENT = new Color(70, 220, 173);
    public static final Color DANGER = new Color(91, 42, 55);
    public static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 13);

    private AppStyle() {}

    public static JPanel panel(LayoutManager layout, Color color, int padding) {
        JPanel p = new JPanel(layout);
        p.setBackground(color);
        p.setBorder(new EmptyBorder(padding, padding, padding, padding));
        return p;
    }
    public static JButton button(String title, boolean primary) {
        JButton b = new JButton(title);
        b.setBackground(primary ? ACCENT : PANEL);
        b.setForeground(primary ? BG : TEXT);
        b.setFont(BOLD);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 12, 10, 12));
        return b;
    }
    public static JLabel label(String value, int size, boolean bold) {
        JLabel l = new JLabel(value);
        l.setForeground(TEXT);
        l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        return l;
    }
    public static JPanel card(String caption, JLabel metric) {
        JPanel p = panel(new BorderLayout(0, 9), SURFACE, 16);
        JLabel text = label(caption, 12, false);
        text.setForeground(MUTED);
        metric.setFont(new Font("SansSerif", Font.BOLD, 26));
        metric.setForeground(TEXT);
        p.add(text, BorderLayout.NORTH);
        p.add(metric, BorderLayout.CENTER);
        return p;
    }
    public static void table(JTable table) {
        table.setBackground(SURFACE);
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(45, 89, 83));
        table.setSelectionForeground(TEXT);
        table.setGridColor(PANEL);
        table.setShowVerticalLines(false);
        table.setRowHeight(38);
        table.setFont(NORMAL);
        JTableHeader header = table.getTableHeader();
        header.setBackground(PANEL);
        header.setForeground(TEXT);
        header.setFont(BOLD);
        header.setPreferredSize(new Dimension(0, 39));
    }
    public static void textField(JTextField field) {
        field.setFont(NORMAL);
        field.setBackground(PANEL);
        field.setForeground(TEXT);
        field.setCaretColor(ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(53, 68, 84)),
                new EmptyBorder(8, 10, 8, 10)));
    }
    public static void combo(JComboBox<?> component) {
        component.setFont(NORMAL);
        component.setBackground(PANEL);
        component.setForeground(TEXT);
    }
    public static void toggle(AbstractButton component) {
        component.setFont(NORMAL);
        component.setBackground(SURFACE);
        component.setForeground(TEXT);
        component.setFocusPainted(false);
    }
    public static void spinner(JSpinner component) {
        component.setFont(NORMAL);
        JComponent editor = component.getEditor();
        if (editor instanceof JSpinner.DefaultEditor e) textField(e.getTextField());
    }
    public static void textArea(JTextArea component) {
        component.setFont(NORMAL);
        component.setLineWrap(true);
        component.setWrapStyleWord(true);
        component.setBackground(PANEL);
        component.setForeground(TEXT);
        component.setCaretColor(ACCENT);
    }
    public static void progress(JProgressBar component) {
        component.setFont(NORMAL);
        component.setForeground(ACCENT);
        component.setBackground(PANEL);
        component.setStringPainted(true);
    }
    public static void tabs(JTabbedPane component) {
        component.setFont(BOLD);
        component.setBackground(SURFACE);
        component.setForeground(TEXT);
    }
    public static JScrollPane scroll(Component component) {
        JScrollPane pane = new JScrollPane(component);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(SURFACE);
        return pane;
    }
}
