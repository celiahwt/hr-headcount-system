/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.dao;

/**
 *
 * @author celia_hwt
 */


import com.hr.app.db.DBConnection;
import com.hr.app.model.Employee;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    // READ all (LEFT JOIN because position can be NULL)
    public List<Employee> findAll() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT e.id, e.name, e.email, e.department_id, e.position_id, "
                + "e.employment_type, e.status, e.hire_date, "
                + "d.name AS dept_name, p.title AS pos_title "
                + "FROM employee e JOIN department d ON e.department_id = d.id "
                + "LEFT JOIN job_position p ON e.position_id = p.id "
                + "ORDER BY e.id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int posId = rs.getInt("position_id");
                Integer pos = rs.wasNull() ? null : posId;
                Employee e = new Employee(rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), rs.getInt("department_id"), pos,
                        rs.getString("employment_type"), rs.getString("status"),
                        rs.getDate("hire_date").toLocalDate());
                e.setDepartmentName(rs.getString("dept_name"));
                e.setPositionTitle(rs.getString("pos_title"));
                list.add(e);
            }
        }
        return list;
    }

    // CREATE
    public void insert(Employee e) throws SQLException {
        String sql = "INSERT INTO employee (name, email, department_id, position_id, "
                + "employment_type, status, hire_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            fill(ps, e);
            ps.executeUpdate();
        }
    }

    // UPDATE
    public void update(Employee e) throws SQLException {
        String sql = "UPDATE employee SET name = ?, email = ?, department_id = ?, position_id = ?, "
                + "employment_type = ?, status = ?, hire_date = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            fill(ps, e);
            ps.setInt(8, e.getId());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM employee WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Validation: is the email used by another employee? (excludeId = 0 when adding)
    public boolean emailExists(String email, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM employee WHERE email = ? AND id <> ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Validation: how many user accounts are linked to this employee?
    public int countLinkedUsers(int employeeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user_account WHERE employee_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Sets parameters 1-7 (shared by insert and update)
    private void fill(PreparedStatement ps, Employee e) throws SQLException {
        ps.setString(1, e.getName());
        ps.setString(2, e.getEmail());
        ps.setInt(3, e.getDepartmentId());
        if (e.getPositionId() == null) ps.setNull(4, Types.INTEGER);
        else ps.setInt(4, e.getPositionId());
        ps.setString(5, e.getEmploymentType());
        ps.setString(6, e.getStatus());
        ps.setDate(7, Date.valueOf(e.getHireDate()));
    }
}