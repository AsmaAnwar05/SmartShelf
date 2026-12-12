
package com.smartshelf.gui;

import com.smartshelf.config.UserSession;
import com.smartshelf.model.User;
import com.smartshelf.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class GuiLauncher {

    private static final AuthService authService =
            new AuthService();

    private static JFrame currentFrame;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GuiLauncher::showWelcome);
    }

    private static void showWelcome() {

        WelcomeFrame welcomeFrame = new WelcomeFrame(
                GuiLauncher::showLogin,
                GuiLauncher::showRegister
        );

        currentFrame = welcomeFrame;
        welcomeFrame.setVisible(true);
    }

    private static void showLogin() {

        JFrame frame = createFrame("SmartShelf - Login");

        LoginPanel loginPanel = new LoginPanel(
                authService,
                GuiLauncher::showDashboard,
                GuiLauncher::showRegister,
                GuiLauncher::showForgotPassword
        );

        frame.setContentPane(loginPanel);
        switchFrame(frame);
    }

    private static void showRegister() {

        RegisterFrame frame = new RegisterFrame(
                authService,
                GuiLauncher::showLogin
        );

        switchFrame(frame);
    }

    private static void showForgotPassword() {

        ForgotPasswordFrame frame = new ForgotPasswordFrame(
                authService,
                GuiLauncher::showLogin
        );

        switchFrame(frame);
    }

    private static void showDashboard(User user) {

        if (user == null || user.getUserId() <= 0) {
            JOptionPane.showMessageDialog(
                    null, "Invalid user information.");
            showLogin();
            return;
        }

        UserSession.setUserId(user.getUserId());

        DashboardFrame dashboard = new DashboardFrame(
                user,
                () -> {
                    UserSession.clear();
                    showWelcome();
                }
        );

        switchFrame(dashboard);
    }

    private static JFrame createFrame(String title) {

        JFrame frame = new JFrame(title);
        frame.setSize(750, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        return frame;
    }

    private static void switchFrame(JFrame newFrame) {

        if (currentFrame != null) {
            currentFrame.dispose();
        }

        currentFrame = newFrame;
        newFrame.setVisible(true);
    }
}
