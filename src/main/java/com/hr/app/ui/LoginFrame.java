/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author celia_hwt
 */
package com.hr.app.ui;

import com.hr.app.dao.UserDAO;
import com.hr.app.model.UserAccount;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    public LoginFrame() {
        setTitle("HR Headcount System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        JLabel title = new JLabel("HR Headcount & Establishment System");
        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        add(title, gc);

        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = 1; add(new JLabel("Username:"), gc);
        gc.gridx = 1;               add(usernameField, gc);
        gc.gridx = 0; gc.gridy = 2; add(new JLabel("Password:"), gc);
        gc.gridx = 1;               add(passwordField, gc);

        JButton loginButton = new JButton("Login");
        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        add(loginButton, gc);

        loginButton.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());   // Enter key also logs in
        getRootPane().setDefaultButton(loginButton);

        pack();
        setSize(420, 280);
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            UserAccount user = new UserDAO().authenticate(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Wrong username or password.",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            } else {
                new MainFrame(user).setVisible(true);
                dispose();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot reach the database. Is the Docker container running?\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
