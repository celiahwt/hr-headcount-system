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
import com.hr.app.dao.EmployeeDAO;
import com.hr.app.dao.JobPositionDAO;
import com.hr.app.model.Department;
import com.hr.app.model.Employee;
import com.hr.app.model.JobPosition;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class EmployeePanel extends JPanel {

    private final EmployeeDAO dao = new EmployeeDAO();
    private final DepartmentDAO deptDao = new DepartmentDAO();
    private final JobPositionDAO posDao = new JobPositionDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Department", "Position", "Type", "Status", "Hire date"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField nameField = new JTextField(14);
    private final JTextField emailField = new JTextField(16);
    private final JComboBox<Department> deptBox = new JComboBox<>();
    private final JComboBox<JobPosition> posBox = new JComboBox<>();
    private final JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"FULL_TIME", "PART_TIME", "CONTRACT"});
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"ACTIVE", "ON_LEAVE", "TERMINATED"});
    private final JTextField hireDateField = new JTextField(9);

    private List<Employee> current = new ArrayList<>(); // same order as table rows
    private int selectedId = 0; // 0 = nothing selected
    private boolean loadingPositions = false;

    public EmployeePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        deptBox.setPreferredSize(new Dimension(160, 28));
        posBox.setPreferredSize(new Dimension(200, 28));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelectedRow();
        });
        // When the department changes, reload the positions for that department
        deptBox.addActionListener(e -> {
            if (!loadingPositions) loadPositionsForSelectedDept();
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
        row1.add(new JLabel("Name:"));
        row1.add(nameField);
        row1.add(new JLabel("Email:"));
        row1.add(emailField);
        row1.add(new JLabel("Department:"));
        row1.add(deptBox);
        row1.add(new JLabel("Position:"));
        row1.add(posBox);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row2.add(new JLabel("Type:"));
        row2.add(typeBox);
        row2.add(new JLabel("Status:"));
        row2.add(statusBox);
        row2.add(new JLabel("Hire date (yyyy-mm-dd):"));
        row2.add(hireDateField);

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
        loadingPositions = true;
        deptBox.removeAllItems();
        try {
            for (Department d : deptDao.findAll()) deptBox.addItem(d);
        } catch (SQLException ex) {
            showError("Could not load departments: " + ex.getMessage());
        }
        loadingPositions = false;
        loadPositionsForSelectedDept();
    }

    private void loadPositionsForSelectedDept() {
        posBox.removeAllItems();
        posBox.addItem(new JobPosition(0, "(none)", 0, null, true, "VACANT")); // id 0 = none
        Department d = (Department) deptBox.getSelectedItem();
        if (d == null) return;
        try {
            for (JobPosition p : posDao.findByDepartment(d.getId())) posBox.addItem(p);
        } catch (SQLException ex) {
            showError("Could not load positions: " + ex.getMessage());
        }
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            current = dao.findAll();
            for (Employee e : current) {
                tableModel.addRow(new Object[]{e.getId(), e.getName(), e.getEmail(),
                        e.getDepartmentName(),
                        e.getPositionTitle() == null ? "(none)" : e.getPositionTitle(),
                        e.getEmploymentType(), e.getStatus(), e.getHireDate()});
            }
        } catch (SQLException ex) {
            showError("Could not load employees: " + ex.getMessage());
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= current.size()) return;
        Employee e = current.get(row);
        selectedId = e.getId();
        nameField.setText(e.getName());
        emailField.setText(e.getEmail());
        typeBox.setSelectedItem(e.getEmploymentType());
        statusBox.setSelectedItem(e.getStatus());
        hireDateField.setText(e.getHireDate().toString());

        // Select department (this reloads positions), then select position
        for (int i = 0; i < deptBox.getItemCount(); i++) {
            if (deptBox.getItemAt(i).getId() == e.getDepartmentId()) {
                deptBox.setSelectedIndex(i);
                break;
            }
        }
        posBox.setSelectedIndex(0);
        for (int i = 0; i < posBox.getItemCount(); i++) {
            if (e.getPositionId() != null && posBox.getItemAt(i).getId() == e.getPositionId()) {
                posBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void clearForm() {
        selectedId = 0;
        nameField.setText("");
        emailField.setText("");
        hireDateField.setText(LocalDate.now().toString());
        typeBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        if (deptBox.getItemCount() > 0) deptBox.setSelectedIndex(0);
        if (posBox.getItemCount() > 0) posBox.setSelectedIndex(0);
        table.clearSelection();
    }

    // Returns an error message, or null if valid
    private String validateInput(int excludeId) throws SQLException {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty()) return "Name cannot be empty.";
        if (name.length() > 100) return "Name must be 100 characters or fewer.";
        if (email.isEmpty()) return "Email cannot be empty.";
        if (email.length() > 100) return "Email must be 100 characters or fewer.";
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
            return "Email format is not valid.";
        if (dao.emailExists(email, excludeId))
            return "Email '" + email + "' is already used by another employee.";
        if (deptBox.getSelectedItem() == null) return "Please choose a department.";

        try {
            LocalDate hire = LocalDate.parse(hireDateField.getText().trim());
            if (hire.isAfter(LocalDate.now())) return "Hire date cannot be in the future.";
        } catch (DateTimeParseException ex) {
            return "Hire date must look like 2024-03-15 (yyyy-mm-dd).";
        }
        return null;
    }

    // Builds an Employee object from the form fields
    private Employee readForm(int id) {
        Department d = (Department) deptBox.getSelectedItem();
        JobPosition p = (JobPosition) posBox.getSelectedItem();
        Integer posId = (p == null || p.getId() == 0) ? null : p.getId();
        return new Employee(id, nameField.getText().trim(), emailField.getText().trim(),
                d.getId(), posId, (String) typeBox.getSelectedItem(),
                (String) statusBox.getSelectedItem(),
                LocalDate.parse(hireDateField.getText().trim()));
    }

    private void onAdd() {
        try {
            String error = validateInput(0);
            if (error != null) { showError(error); return; }
            dao.insert(readForm(0));
            loadTable();
            clearForm();
            showInfo("Employee added.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        if (selectedId == 0) { showError("Select an employee in the table first."); return; }
        try {
            String error = validateInput(selectedId);
            if (error != null) { showError(error); return; }

            // Warn when terminating an employee who has a login account
            if ("TERMINATED".equals(statusBox.getSelectedItem())) {
                int linked = dao.countLinkedUsers(selectedId);
                if (linked > 0) {
                    int choice = JOptionPane.showConfirmDialog(this,
                            "This employee is linked to " + linked + " user account(s).\n"
                            + "Mark as TERMINATED anyway?",
                            "Confirm termination", JOptionPane.YES_NO_OPTION);
                    if (choice != JOptionPane.YES_OPTION) return;
                }
            }

            dao.update(readForm(selectedId));
            loadTable();
            clearForm();
            showInfo("Employee updated.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        if (selectedId == 0) { showError("Select an employee in the table first."); return; }
        try {
            int linked = dao.countLinkedUsers(selectedId);
            if (linked > 0) {
                showError("Cannot delete: this employee is linked to " + linked
                        + " user account(s).\nSet the status to TERMINATED and press Update instead.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete this employee?", "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;

            dao.delete(selectedId);
            loadTable();
            clearForm();
            showInfo("Employee deleted.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            showError("Cannot delete: other records still reference this employee.");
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
