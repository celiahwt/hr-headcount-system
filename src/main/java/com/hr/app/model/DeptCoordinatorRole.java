/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author celia_hwt
 */

package com.hr.app.model;

import com.hr.app.ui.DeptEmployeePanel;
import com.hr.app.ui.OverviewPanel;
import com.hr.app.ui.WorkRequestPanel;
import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class DeptCoordinatorRole extends Role {

    @Override
    public String getDisplayName() { return "Department Coordinator"; }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        JTabbedPane tabs = new JTabbedPane();

        OverviewPanel overviewPanel = new OverviewPanel(user);
        DeptEmployeePanel deptPanel = new DeptEmployeePanel(user.getUsername());
        WorkRequestPanel requestPanel = new WorkRequestPanel(user.getUsername());

        tabs.addTab("Overview", overviewPanel);
        tabs.addTab("My Department", deptPanel);
        tabs.addTab("Work Requests", requestPanel);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == overviewPanel) overviewPanel.refresh();
            else if (tabs.getSelectedComponent() == deptPanel) deptPanel.refresh();
            else if (tabs.getSelectedComponent() == requestPanel) requestPanel.refresh();
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }
}