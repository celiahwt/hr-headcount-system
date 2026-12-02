/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author celia_hwt
 */


package com.hr.app.model;

import com.hr.app.ui.JobPositionPanel;
import com.hr.app.ui.ReportPanel;
import com.hr.app.ui.WorkRequestPanel;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class HRManagerRole extends Role {
    @Override
    public String getDisplayName() { return "HR Manager"; }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Overview", buildPlaceholder("HR Manager Dashboard", user,
                "Approve headcount and establishment reports",
                "Handle establishment change requests",
                "Monitor vacancies", "Review department data"));

        JobPositionPanel positionPanel = new JobPositionPanel();
        ReportPanel reportPanel = new ReportPanel(user.getUsername());
        WorkRequestPanel requestPanel = new WorkRequestPanel(user.getUsername());
        tabs.addTab("Positions", positionPanel);
        tabs.addTab("Reports", reportPanel);
        tabs.addTab("Work Requests", requestPanel);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == positionPanel) positionPanel.refresh();
            else if (tabs.getSelectedComponent() == reportPanel) reportPanel.refresh();
            else if (tabs.getSelectedComponent() == requestPanel) requestPanel.refresh();
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }
}