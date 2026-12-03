package com.smartshelf.gui;

import com.smartshelf.model.User;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class DashboardFrame extends JFrame {

    private final User user;
    private final Runnable onLogout;

    public DashboardFrame(User user, Runnable onLogout) {
        this.user = user;
        this.onLogout = onLogout;
        buildDashboard();
    }

    private void buildDashboard() {

        setTitle("SmartShelf - Dashboard");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // Heading
        JLabel heading = new JLabel(
                "Welcome, " + user.getFullName(),
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(35, 75, 120));

        JLabel subtitle = new JLabel(
                "SmartShelf Inventory Management System",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setOpaque(false);
        topPanel.add(heading);
        topPanel.add(subtitle);

        // Menu Buttons
        JPanel menuPanel = new JPanel(new GridLayout(0, 2, 25, 25));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(
                BorderFactory.createEmptyBorder(35, 80, 35, 80)
        );

        JButton inventoryButton = createButton("Inventory");
        JButton productsButton = createButton("Products");
        JButton stockButton = createButton("Stock Management");
        JButton reportsButton = createButton("Reports");
        JButton profileButton = createButton("My Profile");

        menuPanel.add(inventoryButton);
        menuPanel.add(productsButton);
        menuPanel.add(stockButton);
        menuPanel.add(reportsButton);
        menuPanel.add(profileButton);

        // Button Actions

        inventoryButton.addActionListener(e ->
                new InventoryFrame().setVisible(true)
        );

        productsButton.addActionListener(e ->
                new ProductsFrame().setVisible(true)
        );

        stockButton.addActionListener(e ->
                new StockPanel().setVisible(true)
        );

        reportsButton.addActionListener(e ->
                new ReportsFrame().setVisible(true)
        );

        profileButton.addActionListener(e ->
                showProfileDialog()
        );

        // Logout Button
        JButton logoutButton = new JButton("Logout");

        logoutButton.setFont(new Font("Arial", Font.BOLD, 15));
        logoutButton.setBackground(new Color(190, 45, 45));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);

        logoutButton.addActionListener(e -> {
            dispose();
            onLogout.run();
        });

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(menuPanel, BorderLayout.CENTER);
        mainPanel.add(logoutButton, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // Button Design
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setBackground(new Color(35, 100, 160));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        return button;
    }

    // My Profile
    private void showProfileDialog() {

        String createdAt = user.getCreatedAt() == null
                ? "Not available"
                : user.getCreatedAt().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a")
        );

        String profileInfo =
                "User ID: " + user.getUserId() + "\n\n" +
                        "Full Name: " + user.getFullName() + "\n\n" +
                        "Username: " + user.getUsername() + "\n\n" +
                        "Created At: " + createdAt;

        JOptionPane.showMessageDialog(
                this,
                profileInfo,
                "My Profile",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}