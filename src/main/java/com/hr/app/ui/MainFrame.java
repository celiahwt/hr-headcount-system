/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author celia_hwt
 */
package com.hr.app.ui;

import com.hr.app.model.UserAccount;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class MainFrame extends JFrame {

    public MainFrame(UserAccount user) {
        setTitle("HR Headcount System - " + user.getRole().getDisplayName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top bar: who is logged in, and a logout button
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        topBar.add(new JLabel("Logged in as: " + user.getUsername()
                + "  (" + user.getRole().getDisplayName() + ")"), BorderLayout.WEST);
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        topBar.add(logout, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Center: each role builds its own screen (polymorphism)
        add(user.getRole().createWorkArea(user), BorderLayout.CENTER);

        setSize(900, 600);
        setLocationRelativeTo(null);
    }
}
