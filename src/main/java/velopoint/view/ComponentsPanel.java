package velopoint.view;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

import javax.swing.*;
import javax.swing.event.ChangeListener;
import java.awt.*;

public class ComponentsPanel extends JPanel {
    public ComponentsPanel() {
        super(new BorderLayout(0, 16));
        setBackground(AppStyle.BG);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        add(AppStyle.label("Компоненты Swing", 26, true), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        AppStyle.tabs(tabs);
        JPanel form = AppStyle.panel(new GridLayout(0, 1, 8, 7), AppStyle.SURFACE, 18);

        JComboBox<String> type = new JComboBox<>(new String[]{"Городской", "Горный", "Дорожный", "Спортивный"});
        AppStyle.combo(type);
        JCheckBox helmet = new JCheckBox("Нужен шлем");
        AppStyle.toggle(helmet);
        JRadioButton standard = new JRadioButton("Стандарт", true);
        JRadioButton premium = new JRadioButton("Премиум");
        AppStyle.toggle(standard);
        AppStyle.toggle(premium);
        ButtonGroup group = new ButtonGroup();
        group.add(standard);
        group.add(premium);
        JPanel radio = AppStyle.panel(new FlowLayout(FlowLayout.LEFT, 10, 0), AppStyle.SURFACE, 0);
        radio.add(standard); radio.add(premium);
        JSpinner hours = new JSpinner(new SpinnerNumberModel(1, 1, 72, 1));
        AppStyle.spinner(hours);
        JTextArea note = new JTextArea(3, 20);
        AppStyle.textArea(note);
        JProgressBar progress = new JProgressBar(0, 100);
        AppStyle.progress(progress);
        ChangeListener update = e -> progress.setValue(Math.min(100, (int) hours.getValue() * 10));
        hours.addChangeListener(update);
        update.stateChanged(null);

        form.add(AppStyle.label("Тип велосипеда (JComboBox)", 13, true)); form.add(type);
        form.add(AppStyle.label("Дополнительные условия (JCheckBox)", 13, true)); form.add(helmet);
        form.add(AppStyle.label("Тариф (JRadioButton)", 13, true)); form.add(radio);
        form.add(AppStyle.label("Количество часов (JSpinner)", 13, true)); form.add(hours);
        form.add(AppStyle.label("Комментарий (JTextArea)", 13, true)); form.add(AppStyle.scroll(note));
        form.add(AppStyle.label("Индикатор часов (JProgressBar)", 13, true)); form.add(progress);

        JButton submit = AppStyle.button("Submit — показать параметры", true);
        submit.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Тип: " + type.getSelectedItem() + "\nШлем: " + (helmet.isSelected() ? "Да" : "Нет")
            + "\nТариф: " + (standard.isSelected() ? "Стандарт" : "Премиум")
            + "\nЧасы: " + hours.getValue() + "\nКомментарий: " + note.getText(),
            "Выбранные параметры", JOptionPane.INFORMATION_MESSAGE));
        form.add(submit);

        tabs.addTab("Настройки аренды", AppStyle.scroll(form));
        JPanel about = AppStyle.panel(new BorderLayout(), AppStyle.SURFACE, 22);
        JTextArea info = new JTextArea("VELOPOINT — демонстрация компонентов Java Swing.\n\n"
                + "Эта форма показывает работу JComboBox, JCheckBox, JRadioButton, "
                + "JSpinner, JTextArea, JProgressBar, JTabbedPane и JOptionPane.\n\n"
                + "Кнопка Submit показывает введённые значения; аренда в БД оформляется на странице велосипедов.");
        info.setEditable(false);
        AppStyle.textArea(info);
        about.add(info, BorderLayout.CENTER);
        tabs.addTab("О компонентах", about);
        add(tabs, BorderLayout.CENTER);
    }
}
