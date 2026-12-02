/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author celia_hwt
 */
package com.hr.app.dao;

import com.hr.app.db.DBConnection;
import com.hr.app.model.Department;
import com.hr.app.model.WorkRequest;
import com.hr.app.model.WorkRequestFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class WorkRequestDAO {

    // The logged-in user, as the work request screen needs to know them
    public static class UserInfo {
        public final int id;
        public final String role;
        public final Integer departmentId; // department of the user's organization, or null

        public UserInfo(int id, String role, Integer departmentId) {
            this.id = id;
            this.role = role;
            this.departmentId = departmentId;
        }
    }

    // A simple id + label pair for dropdowns
    public static class Choice {
        public final int id;
        public final String label;

        public Choice(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() { return label; }
    }

    private static final String SELECT =
            "SELECT w.id, w.type, w.message, w.status, w.sender_id, w.receiver_id, "
            + "w.request_date, w.resolve_date, w.resolution_note, "
            + "w.report_id, w.department_id, w.position_id, w.employee_id, "
            + "s.username AS sender_name, r.username AS receiver_name, "
            + "d.name AS dept_name, p.title AS pos_title, e.name AS emp_name, "
            + "rp.type AS rep_type, rp.period AS rep_period "
            + "FROM work_request w "
            + "JOIN user_account s ON w.sender_id = s.id "
            + "LEFT JOIN user_account r ON w.receiver_id = r.id "
            + "LEFT JOIN department d ON w.department_id = d.id "
            + "LEFT JOIN job_position p ON w.position_id = p.id "
            + "LEFT JOIN employee e ON w.employee_id = e.id "
            + "LEFT JOIN report rp ON w.report_id = rp.id ";

    // ---------- lookups ----------

    public UserInfo lookupUser(String username) throws SQLException {
        String sql = "SELECT u.id, u.role, d.id AS dept_id "
                + "FROM user_account u LEFT JOIN department d ON d.organization_id = u.organization_id "
                + "WHERE u.username = ? ORDER BY d.id LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new UserInfo(rs.getInt("id"), rs.getString("role"), getInt(rs, "dept_id"));
            }
        }
    }

    // Only departments that belong to Business Operations
    public List<Department> findBusinessDepartments() throws SQLException {
        List<Department> list = new ArrayList<>();
        String sql = "SELECT d.id, d.name, d.organization_id FROM department d "
                + "JOIN organization o ON d.organization_id = o.id "
                + "WHERE o.type = 'DEPARTMENT' ORDER BY d.name";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Department(rs.getInt("id"), rs.getString("name"),
                        rs.getInt("organization_id")));
            }
        }
        return list;
    }

    public List<Choice> findEmployeeChoices() throws SQLException {
        List<Choice> list = new ArrayList<>();
        String sql = "SELECT e.id, e.name, d.name AS dept FROM employee e "
                + "JOIN department d ON e.department_id = d.id ORDER BY e.name";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Choice(rs.getInt("id"),
                        rs.getString("name") + " (" + rs.getString("dept") + ")"));
            }
        }
        return list;
    }

    // Only DRAFT reports can be sent for approval
    public List<Choice> findDraftReports() throws SQLException {
        List<Choice> list = new ArrayList<>();
        String sql = "SELECT id, type, period FROM report WHERE status = 'DRAFT' ORDER BY id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Choice(rs.getInt("id"),
                        "#" + rs.getInt("id") + " " + rs.getString("type") + " " + rs.getString("period")));
            }
        }
        return list;
    }

    // Who receives this request? Returns null when nobody can.
    public Integer findReceiver(WorkRequest w) throws SQLException {
        boolean byDepartment = "DEPT_COORDINATOR".equals(w.getReceiverRole())
                && w.getDepartmentId() != null;
        String sql = byDepartment
                ? "SELECT u.id FROM user_account u JOIN department d ON u.organization_id = d.organization_id "
                  + "WHERE d.id = ? AND u.role = 'DEPT_COORDINATOR' AND u.active = 1 ORDER BY u.id LIMIT 1"
                : "SELECT id FROM user_account WHERE role = ? AND active = 1 ORDER BY id LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (byDepartment) ps.setInt(1, w.getDepartmentId());
            else ps.setString(1, w.getReceiverRole());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    // ---------- reading requests ----------

    public List<WorkRequest> findAll() throws SQLException {
        return query("ORDER BY w.id DESC", null);
    }

    public List<WorkRequest> findInbox(int userId) throws SQLException {
        return query("WHERE w.receiver_id = ? ORDER BY w.id DESC", userId);
    }

    public List<WorkRequest> findOutbox(int userId) throws SQLException {
        return query("WHERE w.sender_id = ? ORDER BY w.id DESC", userId);
    }

    private List<WorkRequest> query(String tail, Integer param) throws SQLException {
        List<WorkRequest> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + tail)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private WorkRequest map(ResultSet rs) throws SQLException {
        WorkRequest w = WorkRequestFactory.create(rs.getString("type"));
        w.setId(rs.getInt("id"));
        w.setMessage(rs.getString("message"));
        w.setStatus(rs.getString("status"));
        w.setSenderId(rs.getInt("sender_id"));
        w.setReceiverId(getInt(rs, "receiver_id"));
        Timestamp req = rs.getTimestamp("request_date");
        w.setRequestDate(req == null ? null : req.toLocalDateTime());
        Timestamp res = rs.getTimestamp("resolve_date");
        w.setResolveDate(res == null ? null : res.toLocalDateTime());
        w.setResolutionNote(rs.getString("resolution_note"));
        w.setReportId(getInt(rs, "report_id"));
        w.setDepartmentId(getInt(rs, "department_id"));
        w.setPositionId(getInt(rs, "position_id"));
        w.setEmployeeId(getInt(rs, "employee_id"));
        w.setSenderName(rs.getString("sender_name"));
        w.setReceiverName(rs.getString("receiver_name"));

        String target = "";
        if (rs.getString("rep_period") != null)
            target = "Report " + rs.getString("rep_type") + " " + rs.getString("rep_period");
        else if (rs.getString("emp_name") != null)
            target = "Employee: " + rs.getString("emp_name");
        else if (rs.getString("pos_title") != null)
            target = "Position: " + rs.getString("pos_title");
        else if (rs.getString("dept_name") != null)
            target = "Department: " + rs.getString("dept_name");
        w.setTarget(target);
        return w;
    }

    // ---------- writing ----------

    // Creates a request with status CREATED. For report approvals the report becomes PENDING_APPROVAL.
    public void create(WorkRequest w) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                if ("REPORT_APPROVAL".equals(w.getTypeCode()) && w.getReportId() != null) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE report SET status = 'PENDING_APPROVAL' WHERE id = ? AND status = 'DRAFT'")) {
                        ps.setInt(1, w.getReportId());
                        if (ps.executeUpdate() != 1)
                            throw new SQLException("That report is no longer a DRAFT.");
                    }
                }
                String sql = "INSERT INTO work_request (type, message, status, sender_id, receiver_id, "
                        + "report_id, department_id, position_id, employee_id) "
                        + "VALUES (?, ?, 'CREATED', ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, w.getTypeCode());
                    ps.setString(2, w.getMessage());
                    ps.setInt(3, w.getSenderId());
                    setInt(ps, 4, w.getReceiverId());
                    setInt(ps, 5, w.getReportId());
                    setInt(ps, 6, w.getDepartmentId());
                    setInt(ps, 7, w.getPositionId());
                    setInt(ps, 8, w.getEmployeeId());
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    // Moves a request to a new status. Only the receiver may do this, and only along the allowed flow.
    public void updateStatus(int id, String newStatus, String note, int actingUserId)
            throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String type = null;
                String current = null;
                Integer receiver = null;
                Integer reportId = null;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT type, status, receiver_id, report_id FROM work_request WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Request not found.");
                        type = rs.getString("type");
                        current = rs.getString("status");
                        receiver = getInt(rs, "receiver_id");
                        reportId = getInt(rs, "report_id");
                    }
                }

                if (receiver == null || receiver.intValue() != actingUserId)
                    throw new SQLException("Only the receiver can change this request.");
                if (!WorkRequest.isValidTransition(current, newStatus))
                    throw new SQLException("A " + current + " request cannot move to " + newStatus + ".");

                boolean closing = newStatus.equals(WorkRequest.COMPLETED)
                        || newStatus.equals(WorkRequest.REJECTED);
                String sql = "UPDATE work_request SET status = ?, resolution_note = ?, resolve_date = "
                        + (closing ? "NOW()" : "NULL") + " WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, newStatus);
                    if (note == null || note.isEmpty()) ps.setNull(2, Types.VARCHAR);
                    else ps.setString(2, note);
                    ps.setInt(3, id);
                    ps.executeUpdate();
                }

                // Report approvals also move the report along
                if ("REPORT_APPROVAL".equals(type) && reportId != null) {
                    String reportSql = null;
                    if (newStatus.equals(WorkRequest.COMPLETED))
                        reportSql = "UPDATE report SET status = 'PUBLISHED', published_date = CURDATE() WHERE id = ?";
                    else if (newStatus.equals(WorkRequest.REJECTED))
                        reportSql = "UPDATE report SET status = 'DRAFT' WHERE id = ?";
                    if (reportSql != null) {
                        try (PreparedStatement ps = c.prepareStatement(reportSql)) {
                            ps.setInt(1, reportId);
                            ps.executeUpdate();
                        }
                    }
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    // ---------- helpers ----------

    private static Integer getInt(ResultSet rs, String column) throws SQLException {
        int v = rs.getInt(column);
        return rs.wasNull() ? null : v;
    }

    private static void setInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) ps.setNull(index, Types.INTEGER);
        else ps.setInt(index, value);
    }
}