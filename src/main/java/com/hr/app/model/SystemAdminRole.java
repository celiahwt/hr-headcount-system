/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;
import javax.swing.JPanel;
import com.hr.app.ui.EnterprisePanel;
import java.awt.BorderLayout;
import javax.swing.JTabbedPane;
import com.hr.app.ui.OrganizationPanel;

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
        EnterprisePanel enterprisePanel = new EnterprisePanel();
        OrganizationPanel organizationPanel = new OrganizationPanel();
        tabs.addTab("Enterprises", enterprisePanel);
        tabs.addTab("Organizations", organizationPanel);

        // Reload the Organizations tab each time it is opened,
        // so new or deleted enterprises show up in the dropdown
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == organizationPanel) {
                organizationPanel.refresh();
            }
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }
}
