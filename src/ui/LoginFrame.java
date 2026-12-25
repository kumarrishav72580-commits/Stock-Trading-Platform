package ui;

import database.DBconnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public LoginFrame() {
        setTitle("Stock Trading Platform - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel heading = new JLabel("USER LOGIN", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        panel.add(heading);
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        JButton loginButton = new JButton("LOGIN");
        JButton registerButton = new JButton("REGISTER");
        JPanel buttons = new JPanel();
        buttons.add(loginButton);
        buttons.add(registerButton);

        add(panel, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> loginUser());
        registerButton.addActionListener(e -> registerUser());

        setVisible(true);
    }

    private void loginUser() {
        String sql = "SELECT user_id FROM users "
                + "WHERE username = ? AND password_hash = SHA2(?, 256)";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usernameField.getText().trim());
            ps.setString(2, new String(passwordField.getPassword()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("user_id");
                    JOptionPane.showMessageDialog(this, "Login Successful!");
                    dispose();
                    new Dashboard(userId).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid Username or Password!");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void registerUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || username.length() > 50 || password.length() < 4) {
            JOptionPane.showMessageDialog(this,
                    "Username 1-50 aur password kam se kam 4 characters ka rakho.");
            return;
        }

        String sql = "INSERT INTO users (user_id, username, password_hash, balance) "
                + "SELECT COALESCE(MAX(user_id), 100) + 1, ?, SHA2(?, 256), 10000 "
                + "FROM users";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Registered! Ab LOGIN dabao.");

        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Ye username pehle se hai!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }
}