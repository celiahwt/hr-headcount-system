/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.ui;

/**
 *
 * @author celia_hwt
 */

import com.hr.app.dao.JobPositionDAO;
import com.hr.app.dao.WorkRequestDAO;
import com.hr.app.model.Department;
import com.hr.app.model.JobPosition;
import com.hr.app.model.WorkRequest;
import com.hr.app.model.WorkRequestFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class WorkRequestPanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String[] COLUMNS = {"ID", "Type", "Status", "From", "To", "About",
            "Message", "Cross-enterprise", "Created", "Resolution note"};

    private final WorkRequestDAO dao = new WorkRequestDAO();
    private final JobPositionDAO posDao = new JobPositionDAO();
    private WorkRequestDAO.UserInfo me;
    private boolean admin;

    private final DefaultTableModel inboxModel = newModel();
    private final DefaultTableModel outboxModel = newModel();
    private final JTable inboxTable = new JTable(inboxModel);
    private final JTable outboxTable = new JTable(outboxModel);
    private List<WorkRequest> inbox = new ArrayList<>();   // same order as inbox rows
    private List<WorkRequest> outbox = new ArrayList<>();

    private final JComboBox<WorkRequest> typeBox = new JComboBox<>();
    private final JComboBox<Object> targetBox = new JComboBox<>();
    private final JLabel targetLabel = new JLabel("Target:");
    private final JTextField messageField = new JTextField(34);

    public WorkRequestPanel(String username) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        try {
            me = dao.lookupUser(username);
        } catch (SQLException ex) {
            showError("Could not load the current user: " + ex.getMessage());
        }
        if (me == null) {
            add(new JLabel("Work requests are unavailable."), BorderLayout.CENTER);
            return;
        }
        admin = "SYSTEM_ADMIN".equals(me.role);

        inboxTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        outboxTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        if (admin) {
            add(titled("All work requests (read only)", inboxTable), BorderLayout.CENTER);
        } else {
            JPanel center = new JPanel(new GridLayout(2, 1, 0, 10));
            center.add(titled("Inbox - requests sent to me", inboxTable));
            center.add(titled("Outbox - requests I sent", outboxTable));
            add(center, BorderLayout.CENTER);
            add(buildSouth(), BorderLayout.SOUTH);
        }
        refresh();
    }

    // Called when the tab is opened
    public void refresh() {
        if (me == null) return;
        loadTables();
        if (typeBox.getItemCount() > 0) loadTargets();
    }

    private static DefaultTableModel newModel() {
        return new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
    }

    private JPanel titled(String title, JTable table) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.add(new JLabel(title), BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildSouth() {
        JPanel south = new JPanel(new GridLayout(0, 1));

        // Row: actions on the selected inbox request
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.add(new JLabel("Selected inbox request:"));
        JButton assignBtn = new JButton("Assign to me");
        JButton startBtn = new JButton("Start work");
        JButton completeBtn = new JButton("Complete");
        JButton rejectBtn = new JButton("Reject");
        assignBtn.addActionListener(e -> changeStatus(WorkRequest.ASSIGNED, false, false));
        startBtn.addActionListener(e -> changeStatus(WorkRequest.IN_PROGRESS, false, false));
        completeBtn.addActionListener(e -> changeStatus(WorkRequest.COMPLETED, false, true));
        rejectBtn.addActionListener(e -> changeStatus(WorkRequest.REJECTED, true, true));
        actions.add(assignBtn);
        actions.add(startBtn);
        actions.add(completeBtn);
        actions.add(rejectBtn);
        south.add(actions);

        // Which request types may this role send? Each type object answers for itself.
        for (String code : WorkRequestFactory.TYPES) {
            WorkRequest t = WorkRequestFactory.create(code);
            if (t.getSenderRole().equals(me.role)) typeBox.addItem(t);
        }
        if (typeBox.getItemCount() > 0) {
            typeBox.setPreferredSize(new Dimension(200, 28));
            targetBox.setPreferredSize(new Dimension(280, 28));
            typeBox.addActionListener(e -> loadTargets());

            JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            row1.add(new JLabel("New request:"));
            row1.add(typeBox);
            row1.add(targetLabel);
            row1.add(targetBox);

            JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            row2.add(new JLabel("Message:"));
            row2.add(messageField);
            JButton submitBtn = new JButton("Submit request");
            submitBtn.addActionListener(e -> onSubmit());
            row2.add(submitBtn);

            south.add(row1);
            south.add(row2);
        }
        return south;
    }

    private void loadTables() {
        try {
            if (admin) {
                inbox = dao.findAll();
                fill(inboxModel, inbox);
            } else {
                inbox = dao.findInbox(me.id);
                outbox = dao.findOutbox(me.id);
                fill(inboxModel, inbox);
                fill(outboxModel, outbox);
            }
        } catch (SQLException ex) {
            showError("Could not load work requests: " + ex.getMessage());
        }
    }

    private void fill(DefaultTableModel model, List<WorkRequest> list) {
        model.setRowCount(0);
        for (WorkRequest w : list) {
            model.addRow(new Object[]{w.getId(), w.getTypeLabel(), w.getStatus(),
                    w.getSenderName(),
                    w.getReceiverName() == null ? "" : w.getReceiverName(),
                    w.getTarget(), w.getMessage(),
                    w.isCrossEnterprise() ? "Yes" : "No",
                    format(w.getRequestDate()),
                    w.getResolutionNote() == null ? "" : w.getResolutionNote()});
        }
    }

    private String format(LocalDateTime t) {
        return t == null ? "" : t.format(FMT);
    }

    // Fills the target dropdown according to the selected request type
    private void loadTargets() {
        targetBox.removeAllItems();
        WorkRequest t = (WorkRequest) typeBox.getSelectedItem();
        if (t == null) return;
        targetLabel.setText(t.getTargetLabel() + ":");
        try {
            switch (t.getTypeCode()) {
                case "HEADCOUNT_VERIFICATION":
                    for (Department d : dao.findBusinessDepartments()) targetBox.addItem(d);
                    break;
                case "ESTABLISHMENT_CHANGE":
                    if (me.departmentId != null) {
                        for (JobPosition p : posDao.findByDepartment(me.departmentId))
                            targetBox.addItem(p);
                    }
                    break;
                case "DATA_CORRECTION":
                    for (WorkRequestDAO.Choice c : dao.findEmployeeChoices()) targetBox.addItem(c);
                    break;
                case "REPORT_APPROVAL":
                    for (WorkRequestDAO.Choice c : dao.findDraftReports()) targetBox.addItem(c);
                    break;
                default:
                    break;
            }
        } catch (SQLException ex) {
            showError("Could not load choices: " + ex.getMessage());
        }
    }

    private void onSubmit() {
        WorkRequest template = (WorkRequest) typeBox.getSelectedItem();
        Object target = targetBox.getSelectedItem();
        String msg = messageField.getText().trim();

        if (template == null) { showError("Choose a request type."); return; }
        if (target == null) {
            showError("There is no " + template.getTargetLabel().toLowerCase()
                    + " available for this request type.");
            return;
        }
        if (msg.isEmpty()) { showError("Message cannot be empty."); return; }
        if (msg.length() > 1000) { showError("Message must be 1000 characters or fewer."); return; }

        WorkRequest w = WorkRequestFactory.create(template.getTypeCode());
        w.setSenderId(me.id);
        w.setMessage(msg);
        switch (w.getTypeCode()) {
            case "HEADCOUNT_VERIFICATION":
                w.setDepartmentId(((Department) target).getId());
                break;
            case "ESTABLISHMENT_CHANGE":
                w.setDepartmentId(me.departmentId);
                w.setPositionId(((JobPosition) target).getId());
                break;
            case "DATA_CORRECTION":
                w.setDepartmentId(me.departmentId);
                w.setEmployeeId(((WorkRequestDAO.Choice) target).id);
                break;
            case "REPORT_APPROVAL":
                w.setReportId(((WorkRequestDAO.Choice) target).id);
                break;
            default:
                break;
        }

        try {
            Integer receiver = dao.findReceiver(w);
            if (receiver == null) {
                showError("No active " + w.getReceiverRole() + " account can receive this request.");
                return;
            }
            w.setReceiverId(receiver);
            dao.create(w);
            messageField.setText("");
            loadTables();
            loadTargets();
            showInfo(w.getTypeLabel() + " request sent.");
        } catch (SQLException ex) {
            showError("Could not send the request: " + ex.getMessage());
        }
    }

    private void changeStatus(String newStatus, boolean noteRequired, boolean askNote) {
        int row = inboxTable.getSelectedRow();
        if (row < 0 || row >= inbox.size()) {
            showError("Select a request in the Inbox table first.");
            return;
        }
        WorkRequest w = inbox.get(row);
        if (!WorkRequest.isValidTransition(w.getStatus(), newStatus)) {
            showError("A " + w.getStatus() + " request cannot move to " + newStatus + ".");
            return;
        }

        String note = null;
        if (askNote) {
            String prompt = noteRequired ? "Reason (required):" : "Note (optional):";
            note = JOptionPane.showInputDialog(this, prompt, newStatus, JOptionPane.QUESTION_MESSAGE);
            if (note == null) return; // cancelled
            note = note.trim();
            if (noteRequired && note.isEmpty()) {
                showError("A reason is required.");
                return;
            }
            if (note.length() > 1000) {
                showError("The note must be 1000 characters or fewer.");
                return;
            }
        }
        try {
            dao.updateStatus(w.getId(), newStatus, note, me.id);
            loadTables();
            if (typeBox.getItemCount() > 0) loadTargets();
            showInfo("Request #" + w.getId() + " is now " + newStatus + ".");
        } catch (SQLException ex) {
            showError("Could not update the request: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
