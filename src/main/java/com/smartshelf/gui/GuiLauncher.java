
package com.smartshelf.gui;

import javax.swing.*;
import java.awt.*;

public class GuiLauncher {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            WelcomeFrame welcomeFrame = new WelcomeFrame(
                    () -> JOptionPane.showMessageDialog(
                            null, "Login selected"
                    ),
                    () -> JOptionPane.showMessageDialog(
                            null, "Register selected"
                    )
            );

            welcomeFrame.setVisible(true);
        });
    }
}
