/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
/**
 *
 * @author celia_hwt
 */


public abstract class Role {

    public abstract String getDisplayName();

    // Each role overrides this to return its own screen
    public abstract JPanel createWorkArea(UserAccount user);

    // Temporary helper that builds a simple placeholder screen
    protected JPanel buildPlaceholder(String title, UserAccount user, String... features) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel(title + " - Welcome, " + user.getUsername());
        header.setFont(header.getFont().deriveFont(Font.BOLD, 20f));
        panel.add(header, BorderLayout.NORTH);

        StringBuilder sb = new StringBuilder("Coming soon:\n\n");
        for (String f : features) {
            sb.append("  - ").append(f).append("\n");
        }
        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setOpaque(false);
        panel.add(area, BorderLayout.CENTER);
        return panel;
    }
}
