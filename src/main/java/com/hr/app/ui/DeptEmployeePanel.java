/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author celia_hwt
 */
package com.hr.app.ui;

import com.hr.app.dao.EmployeeDAO;
import com.hr.app.dao.ReportDAO;
import com.hr.app.dao.WorkRequestDAO;
import com.hr.app.model.Employee;
import com.hr.app.model.ReportLine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

// Read-only view of one department: its employees and its headcount figures
public class DeptEmployeePanel extends JPanel {

    private final EmployeeDAO empDao = new EmployeeDAO();
    private final ReportDAO reportDao = new ReportDAO();
    private final String username;
    private Integer departmentId;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Position", "Type", "Status", "Hire date"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel summary = new JLabel(" ");

    public DeptEmployeePanel(String username) {
        this.username = username;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        summary.setFont(summary.getFont().deriveFont(Font.BOLD, 14f));
        add(summary, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel("Read only. To fix a record, send a Data Correction request."),
                BorderLayout.SOUTH);

        try {
            WorkRequestDAO.UserInfo me = new WorkRequestDAO().lookupUser(username);
            departmentId = (me == null) ? null : me.departmentId;
        } catch (SQLException ex) {
            showError("Could not load the current user: " + ex.getMessage());
        }
        refresh();
    }

    // Called when the tab is opened
    public void refresh() {
        model.setRowCount(0);
        if (departmentId == null) {
            summary.setText("Your account is not linked to a department.");
            return;
        }
        try {
            for (Employee e : empDao.findAll()) {
                if (e.getDepartmentId() != departmentId) continue;
                model.addRow(new Object[]{e.getId(), e.getName(), e.getEmail(),
                        e.getPositionTitle() == null ? "(none)" : e.getPositionTitle(),
                        e.getEmploymentType(), e.getStatus(), e.getHireDate()});
            }
            for (ReportLine l : reportDao.calculate()) {
                if (l.getDepartmentId() == departmentId) {
                    summary.setText(l.getDepartmentName() + ":  Headcount " + l.getHeadcount()
                            + "   Establishment " + l.getEstablishment()
                            + "   Vacancy " + l.getVacancy());
                }
            }
        } catch (SQLException ex) {
            showError("Could not load department data: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}