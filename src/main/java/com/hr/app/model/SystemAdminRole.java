/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

import com.hr.app.ui.EmployeePanel;
import com.hr.app.ui.EnterprisePanel;
import com.hr.app.ui.JobPositionPanel;
import com.hr.app.ui.OrganizationPanel;
import com.hr.app.ui.ReportPanel;
import com.hr.app.ui.UserAccountPanel;
import com.hr.app.ui.WorkRequestPanel;

import java.awt.BorderLayout;
import javax.swing.JPanel;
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

        EnterprisePanel enterprisePanel = new EnterprisePanel();
        OrganizationPanel organizationPanel = new OrganizationPanel();
        UserAccountPanel userPanel = new UserAccountPanel(user.getUsername());
        EmployeePanel employeePanel = new EmployeePanel();
        JobPositionPanel positionPanel = new JobPositionPanel();
        ReportPanel reportPanel = new ReportPanel(user.getUsername());
        WorkRequestPanel requestPanel = new WorkRequestPanel(user.getUsername());

        tabs.addTab("Enterprises", enterprisePanel);
        tabs.addTab("Organizations", organizationPanel);
        tabs.addTab("User Accounts", userPanel);
        tabs.addTab("Employees", employeePanel);
        tabs.addTab("Positions", positionPanel);
        tabs.addTab("Reports", reportPanel);
        tabs.addTab("Work Requests", requestPanel);

        // Reload a tab each time it is opened so dropdowns and figures stay current
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == organizationPanel) {
                organizationPanel.refresh();
            } else if (tabs.getSelectedComponent() == userPanel) {
                userPanel.refresh();
            } else if (tabs.getSelectedComponent() == employeePanel) {
                employeePanel.refresh();
            } else if (tabs.getSelectedComponent() == positionPanel) {
                positionPanel.refresh();
            } else if (tabs.getSelectedComponent() == reportPanel) {
                reportPanel.refresh();
            } else if (tabs.getSelectedComponent() == requestPanel) {
                requestPanel.refresh();
            }
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }
}