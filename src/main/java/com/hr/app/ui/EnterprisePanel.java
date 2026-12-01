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
import com.hr.app.model.Enterprise;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class EnterprisePanel extends JPanel {

    private final EnterpriseDAO dao = new EnterpriseDAO();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{"ID", "Name", "Type"}, 0) {
                @Override
                public boolean isCellEditable(int row, int col) { return false; }
            };
    private final JTable table = new JTable(tableModel);

    private final JTextField nameField = new JTextField(20);
    private final JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"HR", "BUSINESS_OPS"});

    private int selectedId = 0; // 0 = nothing selected

    public EnterprisePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        // When a row is clicked, copy it into the form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        loadTable();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Type:"));
        form.add(typeBox);

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");

        addBtn.addActionListener(e -> onAdd());
        updateBtn.addActionListener(e -> onUpdate());
        deleteBtn.addActionListener(e -> onDelete());
        clearBtn.addActionListener(e -> clearForm());

        form.add(addBtn);
        form.add(updateBtn);
        form.add(deleteBtn);
        form.add(clearBtn);
        return form;
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            List<Enterprise> list = dao.findAll();
            for (Enterprise en : list) {
                tableModel.addRow(new Object[]{en.getId(), en.getName(), en.getType()});
            }
        } catch (SQLException ex) {
            showError("Could not load enterprises: " + ex.getMessage());
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        nameField.setText((String) tableModel.getValueAt(row, 1));
        typeBox.setSelectedItem(tableModel.getValueAt(row, 2));
    }

    private void clearForm() {
        selectedId = 0;
        nameField.setText("");
        typeBox.setSelectedIndex(0);
        table.clearSelection();
    }

    // Returns an error message, or null if the input is valid
    private String validateInput(int excludeId) throws SQLException {
        String name = nameField.getText().trim();
        if (name.isEmpty()) return "Name cannot be empty.";
        if (name.length() > 100) return "Name must be 100 characters or fewer.";
        if (dao.nameExists(name, excludeId)) return "An enterprise named '" + name + "' already exists.";
        return null;
    }

    private void onAdd() {
        try {
            String error = validateInput(0);
            if (error != null) { showError(error); return; }

            dao.insert(new Enterprise(0, nameField.getText().trim(),
                    (String) typeBox.getSelectedItem()));
            loadTable();
            clearForm();
            showInfo("Enterprise added.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        if (selectedId == 0) { showError("Select an enterprise in the table first."); return; }
        try {
            String error = validateInput(selectedId);
            if (error != null) { showError(error); return; }

            dao.update(new Enterprise(selectedId, nameField.getText().trim(),
                    (String) typeBox.getSelectedItem()));
            loadTable();
            clearForm();
            showInfo("Enterprise updated.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        if (selectedId == 0) { showError("Select an enterprise in the table first."); return; }
        try {
            int orgCount = dao.countOrganizations(selectedId);
            if (orgCount > 0) {
                showError("Cannot delete: this enterprise still has " + orgCount
                        + " organization(s). Delete or move them first.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete this enterprise?", "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;

            dao.delete(selectedId);
            loadTable();
            clearForm();
            showInfo("Enterprise deleted.");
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