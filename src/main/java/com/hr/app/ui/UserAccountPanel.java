/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.ui;

import com.hr.app.dao.OrganizationDAO;
import com.hr.app.dao.UserAdminDAO;
import com.hr.app.model.Organization;
import com.hr.app.model.UserRow;
import com.hr.app.util.PasswordUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class UserAccountPanel extends JPanel {

    private final UserAdminDAO dao = new UserAdminDAO();
    private final OrganizationDAO orgDao = new OrganizationDAO();
    private final String currentUsername; // the logged-in admin

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{"ID", "Username", "Role", "Organization", "Active"}, 0) {
                @Override
                public boolean isCellEditable(int row, int col) { return false; }
            };
    private final JTable table = new JTable(tableModel);

    private final JTextField usernameField = new JTextField(14);
    private final JPasswordField passwordField = new JPasswordField(14);
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{
            "SYSTEM_ADMIN", "HR_MANAGER", "HR_COORDINATOR", "DEPT_COORDINATOR"});
    private final JComboBox<Organization> orgBox = new JComboBox<>();
    private final JCheckBox activeBox = new JCheckBox("Active", true);

    private List<UserRow> current = new ArrayList<>(); // same order as table rows
    private int selectedId = 0; // 0 = nothing selected

    public UserAccountPanel(String currentUsername) {
        this.currentUsername = currentUsername;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelectedRow();
        });

        roleBox.setPreferredSize(new Dimension(170, 28));
        orgBox.setPreferredSize(new Dimension(220, 28));
        refresh();
    }

    // Reloads the organization dropdown and the table (called when the tab is opened)
    public void refresh() {
        loadOrganizations();
        loadTable();
        clearForm();
    }

    private JPanel buildFormPanel() {
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row1.add(new JLabel("Username:"));
        row1.add(usernameField);
        row1.add(new JLabel("Password:"));
        row1.add(passwordField);
        row1.add(new JLabel("Role:"));
        row1.add(roleBox);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row2.add(new JLabel("Organization:"));
        row2.add(orgBox);
        row2.add(activeBox);
        JLabel hint = new JLabel("(when editing, leave password blank to keep it)");
        hint.setForeground(Color.GRAY);
        row2.add(hint);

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

    private void loadOrganizations() {
        orgBox.removeAllItems();
        orgBox.addItem(new Organization(0, "(none)", "", 0)); // id 0 = no organization
        try {
            for (Organization o : orgDao.findAll()) orgBox.addItem(o);
        } catch (SQLException ex) {
            showError("Could not load organizations: " + ex.getMessage());
        }
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            current = dao.findAll();
            for (UserRow u : current) {
                tableModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole(),
                        u.getOrganizationName() == null ? "(none)" : u.getOrganizationName(),
                        u.isActive() ? "Yes" : "No"});
            }
        } catch (SQLException ex) {
            showError("Could not load user accounts: " + ex.getMessage());
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= current.size()) return;
        UserRow u = current.get(row);
        selectedId = u.getId();
        usernameField.setText(u.getUsername());
        passwordField.setText("");
        roleBox.setSelectedItem(u.getRole());
        activeBox.setSelected(u.isActive());
        orgBox.setSelectedIndex(0);
        for (int i = 0; i < orgBox.getItemCount(); i++) {
            Integer orgId = u.getOrganizationId();
            if (orgId != null && orgBox.getItemAt(i).getId() == orgId) {
                orgBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void clearForm() {
        selectedId = 0;
        usernameField.setText("");
        passwordField.setText("");
        roleBox.setSelectedIndex(0);
        if (orgBox.getItemCount() > 0) orgBox.setSelectedIndex(0);
        activeBox.setSelected(true);
        table.clearSelection();
    }

    // Returns an error message, or null if valid.
    private String validateInput(int excludeId, boolean passwordRequired) throws SQLException {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleBox.getSelectedItem();
        Organization org = (Organization) orgBox.getSelectedItem();

        if (username.isEmpty()) return "Username cannot be empty.";
        if (username.length() < 3 || username.length() > 50)
            return "Username must be 3 to 50 characters.";
        if (!username.matches("[A-Za-z0-9_]+"))
            return "Username may contain only letters, digits and underscores.";
        if (dao.usernameExists(username, excludeId))
            return "Username '" + username + "' is already taken.";

        if (passwordRequired && password.isEmpty()) return "Password cannot be empty.";
        if (!password.isEmpty() && password.length() < 8)
            return "Password must be at least 8 characters.";

        if (role == null) return "Please choose a role.";

        String orgType = (org == null) ? "" : org.getType();
        switch (role) {
            case "HR_MANAGER":
            case "HR_COORDINATOR":
                if (!orgType.equals("HR_RECORDS") && !orgType.equals("WORKFORCE_REPORTING"))
                    return role + " must belong to an HR organization (HR Records or Workforce Reporting).";
                break;
            case "DEPT_COORDINATOR":
                if (!orgType.equals("DEPARTMENT"))
                    return "DEPT_COORDINATOR must belong to a DEPARTMENT organization.";
                break;
            default:
                break; // SYSTEM_ADMIN: organization is optional
        }
        return null;
    }

    private Integer selectedOrgId() {
        Organization org = (Organization) orgBox.getSelectedItem();
        return (org == null || org.getId() == 0) ? null : org.getId();
    }

    private void onAdd() {
        try {
            String error = validateInput(0, true);
            if (error != null) { showError(error); return; }

            String hash = PasswordUtil.hash(new String(passwordField.getPassword()));
            dao.insert(usernameField.getText().trim(), hash,
                    (String) roleBox.getSelectedItem(), selectedOrgId(), activeBox.isSelected());
            loadTable();
            clearForm();
            showInfo("User account added.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        if (selectedId == 0) { showError("Select a user account in the table first."); return; }
        try {
            String error = validateInput(selectedId, false);
            if (error != null) { showError(error); return; }

            UserRow selected = current.get(table.getSelectedRow());
            if (selected.getUsername().equals(currentUsername)) {
                if (!activeBox.isSelected()) {
                    showError("You cannot deactivate your own account.");
                    return;
                }
                if (!"SYSTEM_ADMIN".equals(roleBox.getSelectedItem())) {
                    showError("You cannot remove your own System Admin role.");
                    return;
                }
            }

            String pw = new String(passwordField.getPassword());
            String hash = pw.isEmpty() ? null : PasswordUtil.hash(pw);
            dao.update(selectedId, usernameField.getText().trim(), hash,
                    (String) roleBox.getSelectedItem(), selectedOrgId(), activeBox.isSelected());
            loadTable();
            clearForm();
            showInfo("User account updated.");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        if (selectedId == 0) { showError("Select a user account in the table first."); return; }
        UserRow selected = current.get(table.getSelectedRow());
        if (selected.getUsername().equals(currentUsername)) {
            showError("You cannot delete your own account.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete user '" + selected.getUsername() + "'?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(selectedId);
            loadTable();
            clearForm();
            showInfo("User account deleted.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            showError("Cannot delete: this user has work requests or audit records.\n"
                    + "Untick 'Active' and press Update to disable the account instead.");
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