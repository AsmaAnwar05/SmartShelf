
package com.smartshelf.gui;

import com.smartshelf.config.UserSession;
import com.smartshelf.model.User;
import com.smartshelf.service.DashboardService;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private final User user;
    private final Runnable onLogout;

    private final DashboardService dashboardService =
            new DashboardService();

    private JLabel totalProductsValue;
    private JLabel totalStockValue;
    private JLabel lowStockValue;
    private JLabel expiringSoonValue;

    public DashboardFrame(User user, Runnable onLogout) {

        if (user == null || user.getUserId() <= 0) {
            throw new IllegalArgumentException(
                    "Valid logged-in user is required."
            );
        }

        this.user = user;
        this.onLogout = onLogout;

        // Store the logged-in user's ID.
        UserSession.setUserId(user.getUserId());

        buildDashboard();
        refreshSummary();
    }

    private void buildDashboard() {

        setTitle("SmartShelf - Dashboard");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(new Color(240, 245, 250));
        main.setBorder(
                BorderFactory.createEmptyBorder(24, 30, 24, 30)
        );

        String fullName = user.getFullName() == null
                ? "User"
                : user.getFullName();

        JLabel heading = new JLabel(
                "Welcome, " + fullName,
                SwingConstants.CENTER
        );

        heading.setFont(
                new Font("Arial", Font.BOLD, 27)
        );

        heading.setForeground(
                new Color(35, 75, 120)
        );

        JLabel subtitle = new JLabel(
                "SmartShelf Inventory & Expiry Management",
                SwingConstants.CENTER
        );

        JPanel header = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        header.setOpaque(false);
        header.add(heading);
        header.add(subtitle);

        main.add(header, BorderLayout.NORTH);

        JPanel summary = new JPanel(
                new GridLayout(2, 2, 16, 16)
        );

        summary.setOpaque(false);

        totalProductsValue =
                addSummaryCard(summary, "Total Products");

        totalStockValue =
                addSummaryCard(summary, "Total Available Stock");

        lowStockValue =
                addSummaryCard(summary, "Low Stock Products");

        expiringSoonValue =
                addSummaryCard(summary, "Expiring Soon Batches");

        JPanel center = new JPanel(
                new BorderLayout(15, 15)
        );

        center.setOpaque(false);
        center.add(summary, BorderLayout.CENTER);

        JPanel menu = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 8)
        );

        menu.setOpaque(false);

        JButton productsButton = new JButton("Products");
        JButton batchesButton = new JButton("Batch Management");
        JButton stockButton = new JButton("Stock In / Stock Out");
        JButton refreshButton = new JButton("Refresh");

        menu.add(productsButton);
        menu.add(batchesButton);
        menu.add(stockButton);
        menu.add(refreshButton);

        productsButton.addActionListener(
                e -> new ProductsFrame(user.getFullName()).setVisible(true)
        );

        batchesButton.addActionListener(
                e -> new InventoryFrame().setVisible(true)
        );

        stockButton.addActionListener(
                e -> new StockPanel().setVisible(true)
        );

        refreshButton.addActionListener(
                e -> refreshSummary()
        );

        center.add(menu, BorderLayout.SOUTH);
        main.add(center, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");

        logoutButton.addActionListener(e -> {

            // Clear the current user's session.
            UserSession.clear();

            dispose();

            if (onLogout != null) {
                onLogout.run();
            }
        });

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.setOpaque(false);
        bottom.add(logoutButton);

        main.add(bottom, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private JLabel addSummaryCard(
            JPanel parent,
            String title
    ) {

        JPanel card = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(210, 220, 230)
                        ),
                        BorderFactory.createEmptyBorder(
                                18, 18, 18, 18
                        )
                )
        );

        JLabel titleLabel = new JLabel(
                title,
                SwingConstants.CENTER
        );

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        JLabel valueLabel = new JLabel(
                "0",
                SwingConstants.CENTER
        );

        valueLabel.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        valueLabel.setForeground(
                new Color(35, 100, 160)
        );

        card.add(titleLabel);
        card.add(valueLabel);

        parent.add(card);

        return valueLabel;
    }

    private void refreshSummary() {

        try {

            totalProductsValue.setText(
                    String.valueOf(
                            dashboardService.getTotalProducts()
                    )
            );

            totalStockValue.setText(
                    String.valueOf(
                            dashboardService.getTotalStock()
                    )
            );

            lowStockValue.setText(
                    String.valueOf(
                            dashboardService.getLowStockCount()
                    )
            );

            expiringSoonValue.setText(
                    String.valueOf(
                            dashboardService.getExpiringSoonCount()
                    )
            );

        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load dashboard data: "
                            + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
