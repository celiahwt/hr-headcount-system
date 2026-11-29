/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;
import javax.swing.JPanel;
import com.hr.app.ui.EnterprisePanel;
import java.awt.BorderLayout;
import javax.swing.JTabbedPane;

/**
 *
 * @author celia_hwt
 */


public class SystemAdminRole extends Role {
    @Override
    public String getDisplayName() { return "System Admin"; }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Overview", buildPlaceholder("System Admin Dashboard", user,
                "Manage enterprises", "Manage organizations",
                "Manage admin accounts", "View all work requests"));
        tabs.addTab("Enterprises", new EnterprisePanel());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }
}
