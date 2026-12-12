
package com.smartshelf;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.gui.GuiLauncher;

import javax.swing.*;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try {
            DatabaseConnection.initializeDatabase();
            GuiLauncher.main(args);

        } catch (SQLException ex) {
            ex.printStackTrace();

            SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(
                            null,
                            "Database initialization failed:\n"
                                    + ex.getMessage(),
                            "SmartShelf Error",
                            JOptionPane.ERROR_MESSAGE
                    )
            );
        }
    }
}
