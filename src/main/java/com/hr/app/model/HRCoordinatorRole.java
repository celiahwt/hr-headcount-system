/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author celia_hwt
 */


package com.hr.app.model;

import com.hr.app.ui.EmployeePanel;
import com.hr.app.ui.ReportPanel;
import com.hr.app.ui.WorkRequestPanel;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class HRCoordinatorRole extends Role {
    @Override
    public String getDisplayName() { return "HR Coordinator"; }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Overview", buildPlaceholder("HR Coordinator Dashboard", user,
                "Maintain employee records", "Generate reports",
                "Verify headcount with departments", "Handle data corrections"));

        EmployeePanel employeePanel = new EmployeePanel();
        ReportPanel reportPanel = new ReportPanel(user.getUsername());
        WorkRequestPanel requestPanel = new WorkRequestPanel(user.getUsername());
        tabs.addTab("Employees", employeePanel);
        tabs.addTab("Reports", reportPanel);
        tabs.addTab("Work Requests", requestPanel);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == employeePanel) employeePanel.refresh();
            else if (tabs.getSelectedComponent() == reportPanel) reportPanel.refresh();
            else if (tabs.getSelectedComponent() == requestPanel) requestPanel.refresh();
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }
}