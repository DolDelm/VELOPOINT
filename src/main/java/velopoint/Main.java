package velopoint;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIManager.put("OptionPane.buttonFont", new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
            new Dashboard().setVisible(true);
        });
    }
}
