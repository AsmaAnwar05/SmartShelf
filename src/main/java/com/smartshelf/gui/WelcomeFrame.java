
package com.smartshelf.gui;

import javax.swing.*;
import java.awt.*;

public class WelcomeFrame extends JFrame {

    private final Runnable loginAction;
    private final Runnable registerAction;

    public WelcomeFrame(Runnable loginAction, Runnable registerAction) {
        this.loginAction = loginAction;
        this.registerAction = registerAction;

        buildForm();
    }

    private void buildForm() {
        setTitle("SmartShelf - Welcome");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 245, 250));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(
                BorderFactory.createEmptyBorder(45, 60, 45, 60)
        );

        JLabel title = new JLabel("SmartShelf");
        title.setFont(new Font("Arial", Font.BOLD, 34));
        title.setForeground(new Color(35, 75, 120));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Smart Inventory Management System"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        styleButton(loginButton);
        styleButton(registerButton);

        loginButton.addActionListener(e -> showLogin());
        registerButton.addActionListener(e -> showRegister());

        card.add(title);
        card.add(Box.createVerticalStrut(12));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(35));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(15));
        card.add(registerButton);

        mainPanel.add(card);
        add(mainPanel);
    }

    public void showLogin() {
        loginAction.run();
    }

    public void showRegister() {
        registerAction.run();
    }

    private void styleButton(JButton button) {
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(220, 42));
        button.setBackground(new Color(35, 100, 160));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setFocusPainted(false);
    }
}

