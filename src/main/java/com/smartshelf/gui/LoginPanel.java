
package com.smartshelf.gui;

import com.smartshelf.model.User;
import com.smartshelf.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {

    private final AuthService authService;
    private final Consumer<User> onLoginSuccess;
    private final Runnable onRegister;
    private final Runnable onForgotPassword;

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginPanel(
            AuthService authService,
            Consumer<User> onLoginSuccess,
            Runnable onRegister,
            Runnable onForgotPassword
    ) {
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;
        this.onRegister = onRegister;
        this.onForgotPassword = onForgotPassword;

        buildForm();
    }

    public void buildForm() {

        setLayout(new GridBagLayout());
        setBackground(new Color(240, 245, 250));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(
                BorderFactory.createEmptyBorder(35, 45, 35, 45)
        );

        JLabel title = new JLabel("Login to SmartShelf");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);

        JButton loginButton = new JButton("Login");

        JLabel registerLink = new JLabel(
                "<html><u>Register here</u></html>"
        );

        JLabel forgotLink = new JLabel(
                "<html><u>Forgot Password?</u></html>"
        );

        registerLink.setForeground(Color.BLUE);
        forgotLink.setForeground(Color.BLUE);

        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgotLink.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton.addActionListener(e -> handleLogin());
        registerLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                openRegister();
            }
        });

        forgotLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                openForgotPassword();
            }
        });

        form.add(title);
        form.add(Box.createVerticalStrut(25));

        form.add(new JLabel("Username"));
        form.add(usernameField);

        form.add(Box.createVerticalStrut(15));

        form.add(new JLabel("Password"));
        form.add(passwordField);

        form.add(Box.createVerticalStrut(25));
        form.add(loginButton);

        form.add(Box.createVerticalStrut(15));
        form.add(forgotLink);

        form.add(Box.createVerticalStrut(12));
        form.add(registerLink);

        add(form);
    }

    public void handleLogin() {

        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        try {
            if (username.isEmpty() || password.length == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter username and password."
                );
                return;
            }

            User user = authService.login(username, password);

            JOptionPane.showMessageDialog(
                    this,
                    "Login successful!"
            );

            onLoginSuccess.accept(user);

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }

    public void openRegister() {
        onRegister.run();
    }

    public void openForgotPassword() {
        onForgotPassword.run();
    }
}
