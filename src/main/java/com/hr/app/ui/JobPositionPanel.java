/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.ui;

/**
 *
 * @author celia_hwt
 */

import com.hr.app.dao.DepartmentDAO;
import com.hr.app.dao.JobPositionDAO;
import com.hr.app.model.Department;
import com.hr.app.model.JobPosition;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class JobPositionPanel extends JPanel {

    private final JobPositionDAO dao = new JobPositionDAO();
    private final DepartmentDAO deptDao = new DepartmentDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Department", "Grade", "Approved", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField titleField = new JTextField(16);
    private final JComboBox<Department> deptBox = new JComboBox<>();
    private final JTextField gradeField = new JTextField(6);
    private final JCheckBox approvedBox = new JCheckBox("Approved", true);
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"VACANT", "FILLED", "FROZEN"});

    private List<JobPosition> current = new ArrayList<>(); // same order as table rows
    private int selectedId = 0; // 0 = nothing selected

    public JobPositionPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        deptBox.setPreferredSize(new Dimension(160, 28));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelectedRow();
        });

        refresh();
    }

    public void refresh() {
        loadDepartments();
        loadTable();
        clearForm();
    }

    private JPanel buildFormPanel() {
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row1.add(new JLabel("Title:"));
        row1.add(titleField);
        row1.add(new JLabel("Department:"));
        row1.add(deptBox);
        row1.add(new JLabel("Grade:"));
        row1.add(gradeField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row2.add(approvedBox);
        row2.add(new JLabel("Status:"));
        row2.add(statusBox);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        addBtn.addActionListener(e -> onAdd());
        updateBtn.addActionListener(e -> onUpdate());
        deleteBtn.addActionListener(e -> onDelete());
        clearBtn.addActionListener(e -> clearForm());
        row3.add(addBtn);
        row3.add(updateBtn);
        row3.add(deleteBtn);
        row3.add(clearBtn);

        JPanel form = new JPanel(new GridLayout(3, 1));
        form.add(row1);
        form.add(row2);
        form.add(row3);
        return form;
    }

    private void loadDepartments() {
        deptBox.removeAllItems();
        try {
            for (Department d : deptDao.findAll()) deptBox.addItem(d);
        } catch (SQLException ex) {
            showError("Could not load departments: " + ex.getMessage());
        }
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            current = dao.findAll();
            for (JobPosition p : current) {
                tableModel.addRow(new Object[]{p.getId(), p.getTitle(), p.getDepartmentName(),
                        p.getGrade() == null ? "" : p.getGrade(),
                        p.isApproved() ? "Yes" : "No", p.getStatus()});
            }
        } catch (SQLException ex) {
            showError("Could not load positions: " + ex.getMessage());
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= current.size()) return;
        JobPosition p = current.get(row);
        selectedId = p.getId();
        titleField.setText(p.getTitle());
        gradeField.setText(p.getGrade() == null ? "" : p.getGrade());
        approvedBox.setSelected(p.isApproved());
        statusBox.setSelectedItem(p.getStatus());
        for (int i = 0; i < deptBox.getItemCount(); i++) {
            if (deptBox.getItemAt(i).getId() == p.getDepartmentId()) {
                deptBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void clearForm() {
        selectedId = 0;
        titleField.setText("");
        gradeField.setText("");
        approvedBox.setSelected(true);
        statusBox.setSelectedIndex(0);
        if (deptBox.getItemCount() > 0) deptBox.setSelectedIndex(0);
        table.clearSelection();
    }

    // Returns an error message, or null if valid
    private String validateInput(int excludeId) throws SQLException {
        String title = titleField.getText().trim();
        String grade = gradeField.getText().trim();
        Department d = (Department) deptBox.getSelectedItem();

        if (title.isEmpty()) return "Title cannot be empty.";
        if (title.length() > 100) return "Title must be 100 characters or fewer.";
        if (grade.length() > 10) return "Grade must be 10 characters or fewer.";
        if (d == null) return "Please choose a department.";
        if (dao.titleExists(title, d.getId(), excludeId))
            return "'" + title + "' already exists in " + d.getName() + ".";
        return null;
    }

    private JobPosition readForm(int id) {
        Department d = (Department) deptBox.getSelectedItem();
        String grade = gradeField.getText().trim();
        return new JobPosition(id, titleField.getText().trim(), d.getId(),
                grade.isEmpty() ? null : grade, approvedBox.isSelected(),
                (String) statusBox.getSelectedItem());
    }

    private void onAdd() {
        try {
            String error = validateInput(0);
            if (error != null) { showError(error); return; }
            dao.insert(readForm(0));
            loadTable();
            clearForm();
            showInfo("Position added.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        if (selectedId == 0) { showError("Select a position in the table first."); return; }
        try {
            String error = validateInput(selectedId);
            if (error != null) { showError(error); return; }

            // A position cannot move department while employees hold it
            JobPosition old = current.get(table.getSelectedRow());
            Department d = (Department) deptBox.getSelectedItem();
            int holders = dao.countEmployees(selectedId);
            if (holders > 0 && old.getDepartmentId() != d.getId()) {
                showError("Cannot move this position to another department: "
                        + holders + " employee(s) currently hold it.");
                return;
            }

            dao.update(readForm(selectedId));
            loadTable();
            clearForm();
            showInfo("Position updated.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        if (selectedId == 0) { showError("Select a position in the table first."); return; }
        try {
            int holders = dao.countEmployees(selectedId);
            if (holders > 0) {
                showError("Cannot delete: " + holders + " employee(s) hold this position.\n"
                        + "Untick 'Approved' or set the status to FROZEN and press Update instead.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete this position?", "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;

            dao.delete(selectedId);
            loadTable();
            clearForm();
            showInfo("Position deleted.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            showError("Cannot delete: other records still reference this position.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}