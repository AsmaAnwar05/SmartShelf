

package com.smartshelf.gui;

import com.smartshelf.service.AuthService;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class RegisterFrame extends JFrame {

    private final AuthService authService;
    private final Runnable onBack;

    private JTextField nameField, usernameField, questionField;
    private JPasswordField passwordField, confirmField, answerField;

    public RegisterFrame(AuthService authService, Runnable onBack) {
        this.authService = authService;
        this.onBack = onBack;

        buildForm();
    }

    private void buildForm() {

        setTitle("SmartShelf - Register");
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 50, 25, 50));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Arial", Font.BOLD, 25));

        nameField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        confirmField = new JPasswordField();
        questionField = new JTextField();
        answerField = new JPasswordField();

        JButton registerButton = new JButton("Register");
        JButton backButton = new JButton("Back to Login");

        panel.add(title);

        panel.add(new JLabel("Full Name"));
        panel.add(nameField);

        panel.add(new JLabel("Username"));
        panel.add(usernameField);

        panel.add(new JLabel("Password"));
        panel.add(passwordField);

        panel.add(new JLabel("Confirm Password"));
        panel.add(confirmField);

        panel.add(new JLabel("Recovery Question"));
        panel.add(questionField);

        panel.add(new JLabel("Recovery Answer"));
        panel.add(answerField);

        panel.add(registerButton);
        panel.add(backButton);

        registerButton.addActionListener(e -> handleRegister());

        backButton.addActionListener(e -> {
            dispose();
            onBack.run();
        });

        add(panel);
    }

    private void handleRegister() {

        char[] password = passwordField.getPassword();
        char[] confirm = confirmField.getPassword();
        char[] answer = answerField.getPassword();

        try {
            authService.register(
                    nameField.getText(),
                    usernameField.getText(),
                    password,
                    confirm,
                    questionField.getText(),
                    answer
            );

            JOptionPane.showMessageDialog(
                    this, "Registration Successful!"
            );

            dispose();
            onBack.run();

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
            Arrays.fill(answer, '\0');

            passwordField.setText("");
            confirmField.setText("");
            answerField.setText("");
        }
    }
}
