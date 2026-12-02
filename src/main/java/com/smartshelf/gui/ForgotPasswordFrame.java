
package com.smartshelf.gui;

import com.smartshelf.service.AuthService;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class ForgotPasswordFrame extends JFrame {
    private final AuthService authService;
    private final Runnable onBack;

    private JTextField usernameField;
    private JLabel questionLabel;
    private JPasswordField answerField, newPasswordField, confirmField;

    public ForgotPasswordFrame(AuthService authService, Runnable onBack) {
        this.authService = authService;
        this.onBack = onBack;
        buildForm();
    }

    private void buildForm() {
        setTitle("SmartShelf - Forgot Password");
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 45, 25, 45));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Reset Password");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        usernameField = new JTextField();
        questionLabel = new JLabel("Recovery question will appear here");
        answerField = new JPasswordField();
        newPasswordField = new JPasswordField();
        confirmField = new JPasswordField();

        JButton getQuestionButton = new JButton("Get Recovery Question");
        JButton resetButton = new JButton("Reset Password");
        JButton backButton = new JButton("Back to Login");

        getQuestionButton.addActionListener(e -> {
            try {
                String question = authService.getRecoveryQuestion(
                        usernameField.getText().trim()
                );
                questionLabel.setText(question);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        resetButton.addActionListener(e -> handleReset());

        backButton.addActionListener(e -> {
            dispose();
            onBack.run();
        });

        panel.add(title);
        panel.add(new JLabel("Username"));
        panel.add(usernameField);
        panel.add(getQuestionButton);
        panel.add(questionLabel);
        panel.add(new JLabel("Recovery Answer"));
        panel.add(answerField);
        panel.add(new JLabel("New Password"));
        panel.add(newPasswordField);
        panel.add(new JLabel("Confirm New Password"));
        panel.add(confirmField);
        panel.add(resetButton);
        panel.add(backButton);

        add(panel);
    }

    private void handleReset() {
        char[] answer = answerField.getPassword();
        char[] password = newPasswordField.getPassword();
        char[] confirm = confirmField.getPassword();

        try {
            boolean success = authService.resetPassword(
                    usernameField.getText().trim(),
                    answer, password, confirm
            );

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Password reset successful!");
                dispose();
                onBack.run();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Password reset failed.");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Reset Failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(answer, '\0');
            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
            answerField.setText("");
            newPasswordField.setText("");
            confirmField.setText("");
        }
    }
}
