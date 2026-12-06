/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.ui;

/**
 *
 * @author celia_hwt
 */

import com.hr.app.dao.DashboardDAO;
import com.hr.app.model.DeptCoordinatorRole;
import com.hr.app.model.HRCoordinatorRole;
import com.hr.app.model.HRManagerRole;
import com.hr.app.model.Role;
import com.hr.app.model.SystemAdminRole;
import com.hr.app.model.UserAccount;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class OverviewPanel extends JPanel {

    private final UserAccount user;
    private final DashboardDAO dao = new DashboardDAO();

    private final JPanel cardsPanel = new JPanel(new GridLayout(1, 0, 12, 12));
    private final JScrollPane tableScroll;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Department", "Headcount", "Establishment", "Vacancy"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }

        @Override
        public Class<?> getColumnClass(int col) {
            return col == 0 ? String.class : Integer.class;
        }
    };

    public OverviewPanel(UserAccount user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Header: welcome text + refresh button
        JPanel header = new JPanel(new BorderLayout());
        JLabel welcome = new JLabel("Welcome, " + user.getUsername()
                + "  -  " + user.getRole().getDisplayName());
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 20f));
        header.add(welcome, BorderLayout.WEST);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> load());
        header.add(refresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table with department figures
        JTable table = new JTable(tableModel);
        table.setRowHeight(26);
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                Component comp = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                if (!selected) {
                    boolean over = value instanceof Integer && (Integer) value < 0;
                    comp.setForeground(over ? Color.RED : t.getForeground());
                }
                return comp;
            }
        });
        tableScroll = new JScrollPane(table);
        boolean ownDeptOnly = user.getRole() instanceof DeptCoordinatorRole;
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                ownDeptOnly ? "Your department: headcount vs establishment"
                            : "Headcount vs establishment by department (red = over-establishment)"));

        JPanel center = new JPanel(new BorderLayout(10, 14));
        center.add(cardsPanel, BorderLayout.NORTH);
        center.add(tableScroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        load();
    }
    
    public void refresh() {
    load();
    }

    private void load() {
        cardsPanel.removeAll();
        tableModel.setRowCount(0);
        try {
            Role role = user.getRole();
            boolean ownDeptOnly = role instanceof DeptCoordinatorRole;

            // Department table + totals
            List<Object[]> rows = dao.departmentSummary(ownDeptOnly ? user.getOrganizationId() : null);
            int totalHeadcount = 0, totalEstablishment = 0, overCount = 0;
            for (Object[] r : rows) {
                tableModel.addRow(r);
                totalHeadcount += (int) r[1];
                totalEstablishment += (int) r[2];
                if ((int) r[3] < 0) overCount++;
            }
            int vacancy = totalEstablishment - totalHeadcount;
            int waiting = dao.countWaitingForUser(user.getId());

            // Cards differ by role
            if (role instanceof SystemAdminRole) {
                addCard("Enterprises", dao.scalar("SELECT COUNT(*) FROM enterprise"));
                addCard("Organizations", dao.scalar("SELECT COUNT(*) FROM organization"));
                addCard("User accounts", dao.scalar("SELECT COUNT(*) FROM user_account WHERE active = 1"));
                addCard("Current employees", dao.scalar("SELECT COUNT(*) FROM employee WHERE status <> 'TERMINATED'"));
                addCard("Open work requests", dao.scalar("SELECT COUNT(*) FROM work_request "
                        + "WHERE status IN ('CREATED','ASSIGNED','IN_PROGRESS')"));
                addCard("Published reports", dao.scalar("SELECT COUNT(*) FROM report WHERE status = 'PUBLISHED'"));
            } else if (role instanceof HRManagerRole) {
                addCard("Waiting for my action", waiting);
                addCard("Reports pending approval", dao.scalar("SELECT COUNT(*) FROM report WHERE status = 'PENDING_APPROVAL'"));
                addCard("Total headcount", totalHeadcount);
                addCard("Total establishment", totalEstablishment);
                addCard("Net vacancies", vacancy);
            } else if (role instanceof HRCoordinatorRole) {
                addCard("Waiting for my action", waiting);
                addCard("Requests I sent (open)", dao.countSentByUser(user.getId()));
                addCard("Draft reports", dao.scalar("SELECT COUNT(*) FROM report WHERE status = 'DRAFT'"));
                addCard("Departments over-established", overCount);
            } else if (role instanceof DeptCoordinatorRole) {
                addCard("My department headcount", totalHeadcount);
                addCard("My department establishment", totalEstablishment);
                addCard("My department vacancies", vacancy);
                addCard("Waiting for my action", waiting);
            }
        } catch (SQLException ex) {
            cardsPanel.add(new JLabel("Could not load data: " + ex.getMessage()));
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private void addCard(String label, int value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 190, 190)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel number = new JLabel(String.valueOf(value), SwingConstants.LEFT);
        number.setFont(number.getFont().deriveFont(Font.BOLD, 28f));
        JLabel text = new JLabel(label);
        text.setForeground(Color.GRAY);
        card.add(number, BorderLayout.NORTH);
        card.add(text, BorderLayout.SOUTH);
        cardsPanel.add(card);
    }
}
