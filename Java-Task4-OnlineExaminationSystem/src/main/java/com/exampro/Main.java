package com.exampro;

import com.exampro.config.DataSeeder;
import com.exampro.config.DatabaseConfig;
import com.exampro.ui.LoginFrame;
import com.exampro.util.ThemeUtil;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        ThemeUtil.applyGlobalLookAndFeel();

        try {
            DatabaseConfig.initializeDatabase();
            DataSeeder.seedIfNeeded();
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "Failed to connect or initialize the MySQL database.\n" +
                            "Please verify MySQL 8 is running and check src/main/resources/db.properties.\n\n" +
                            "Details: " + e.getMessage(),
                    "ExamPro Database Error",
                    JOptionPane.ERROR_MESSAGE
            ));
            return;
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
