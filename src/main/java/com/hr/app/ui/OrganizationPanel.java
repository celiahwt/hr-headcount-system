/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author celia_hwt
 */
package com.hr.app.ui;

import com.hr.app.dao.EnterpriseDAO;
import com.hr.app.dao.OrganizationDAO;
import com.hr.app.model.Enterprise;
import com.hr.app.model.Organization;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class OrganizationPanel extends JPanel {

    private final OrganizationDAO dao = new OrganizationDAO();
    private final EnterpriseDAO enterpriseDao = new EnterpriseDAO();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{"ID", "Name", "Type", "Enterprise"}, 0) {
                @Override
                public boolean isCellEditable(int row, int col) { return false; }
            };
    private final JTable table = new JTable(tableModel);

    private final JTextField nameField = new JTextField(18);
    private final JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"HR_RECORDS", "WORKFORCE_REPORTING", "DEPARTMENT"});
    private final JComboBox<Enterprise> enterpriseBox = new JComboBox<>();

    private List<Organization> current = new ArrayList<>(); // same order as table rows
    private int selectedId = 0; // 0 = nothing selected

    public OrganizationPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelectedRow();
        });

        refresh();
    }

    // Reloads the enterprise dropdown and the table (called when the tab is opened)
    public void refresh() {
        loadEnterprises();
        loadTable();
        clearForm();
    }

        private JPanel buildFormPanel() {
        // Row 1: input fields
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row1.add(new JLabel("Name:"));
        row1.add(nameField);
        row1.add(new JLabel("Type:"));
        row1.add(typeBox);
        row1.add(new JLabel("Enterprise:"));
        row1.add(enterpriseBox);

        // Row 2: buttons
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");

        addBtn.addActionListener(e -> onAdd());
        updateBtn.addActionListener(e -> onUpdate());
        deleteBtn.addActionListener(e -> onDelete());
        clearBtn.addActionListener(e -> clearForm());

        row2.add(addBtn);
        row2.add(updateBtn);
        row2.add(deleteBtn);
        row2.add(clearBtn);

        JPanel form = new JPanel(new GridLayout(2, 1));
        form.add(row1);
        form.add(row2);
        return form;
    }

    private void loadEnterprises() {
        enterpriseBox.removeAllItems();
        try {
            for (Enterprise en : enterpriseDao.findAll()) enterpriseBox.addItem(en);
        } catch (SQLException ex) {
            showError("Could not load enterprises: " + ex.getMessage());
        }
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            current = dao.findAll();
            for (Organization o : current) {
                tableModel.addRow(new Object[]{o.getId(), o.getName(), o.getType(), o.getEnterpriseName()});
            }
        } catch (SQLException ex) {
            showError("Could not load organizations: " + ex.getMessage());
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= current.size()) return;
        Organization o = current.get(row);
        selectedId = o.getId();
        nameField.setText(o.getName());
        typeBox.setSelectedItem(o.getType());
        for (int i = 0; i < enterpriseBox.getItemCount(); i++) {
            if (enterpriseBox.getItemAt(i).getId() == o.getEnterpriseId()) {
                enterpriseBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void clearForm() {
        selectedId = 0;
        nameField.setText("");
        typeBox.setSelectedIndex(0);
        if (enterpriseBox.getItemCount() > 0) enterpriseBox.setSelectedIndex(0);
        table.clearSelection();
    }

    // Returns an error message, or null if valid
    private String validateInput(int excludeId) throws SQLException {
        String name = nameField.getText().trim();
        Enterprise en = (Enterprise) enterpriseBox.getSelectedItem();
        String type = (String) typeBox.getSelectedItem();

        if (name.isEmpty()) return "Name cannot be empty.";
        if (name.length() > 100) return "Name must be 100 characters or fewer.";
        if (en == null) return "Please choose an enterprise.";

        // Business rule: DEPARTMENT orgs belong to Business Ops, the other two to HR
        boolean isDept = type.equals("DEPARTMENT");
        if (isDept && !en.getType().equals("BUSINESS_OPS"))
            return "DEPARTMENT organizations must belong to a BUSINESS_OPS enterprise.";
        if (!isDept && !en.getType().equals("HR"))
            return type + " organizations must belong to an HR enterprise.";

        if (dao.nameExists(name, en.getId(), excludeId))
            return "'" + name + "' already exists in " + en.getName() + ".";
        return null;
    }

    private void onAdd() {
        try {
            String error = validateInput(0);
            if (error != null) { showError(error); return; }

            Enterprise en = (Enterprise) enterpriseBox.getSelectedItem();
            dao.insert(new Organization(0, nameField.getText().trim(),
                    (String) typeBox.getSelectedItem(), en.getId()));
            loadTable();
            clearForm();
            showInfo("Organization added.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        if (selectedId == 0) { showError("Select an organization in the table first."); return; }
        try {
            String error = validateInput(selectedId);
            if (error != null) { showError(error); return; }

            Enterprise en = (Enterprise) enterpriseBox.getSelectedItem();
            dao.update(new Organization(selectedId, nameField.getText().trim(),
                    (String) typeBox.getSelectedItem(), en.getId()));
            loadTable();
            clearForm();
            showInfo("Organization updated.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        if (selectedId == 0) { showError("Select an organization in the table first."); return; }
        try {
            int users = dao.countUsers(selectedId);
            if (users > 0) {
                showError("Cannot delete: " + users + " user account(s) belong to this organization.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete this organization?", "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;

            dao.delete(selectedId);
            loadTable();
            clearForm();
            showInfo("Organization deleted.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            // Some other table (departments, positions, requests...) still points at this row
            showError("Cannot delete: other records still reference this organization.");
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
