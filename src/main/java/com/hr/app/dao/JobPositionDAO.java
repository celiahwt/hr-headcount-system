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
import com.hr.app.model.JobPosition;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JobPositionDAO {

    // Used by the Employee screen: positions of one department
    public List<JobPosition> findByDepartment(int departmentId) throws SQLException {
        List<JobPosition> list = new ArrayList<>();
        String sql = "SELECT id, title, department_id, grade, approved, status "
                + "FROM job_position WHERE department_id = ? ORDER BY title";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // READ all, with the department name (for the table)
    public List<JobPosition> findAll() throws SQLException {
        List<JobPosition> list = new ArrayList<>();
        String sql = "SELECT p.id, p.title, p.department_id, p.grade, p.approved, p.status, "
                + "d.name AS dept_name "
                + "FROM job_position p JOIN department d ON p.department_id = d.id "
                + "ORDER BY p.id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                JobPosition p = map(rs);
                p.setDepartmentName(rs.getString("dept_name"));
                list.add(p);
            }
        }
        return list;
    }

    // CREATE
    public void insert(JobPosition p) throws SQLException {
        String sql = "INSERT INTO job_position (title, department_id, grade, approved, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getTitle());
            ps.setInt(2, p.getDepartmentId());
            ps.setString(3, p.getGrade());
            ps.setBoolean(4, p.isApproved());
            ps.setString(5, p.getStatus());
            ps.executeUpdate();
        }
    }

    // UPDATE
    public void update(JobPosition p) throws SQLException {
        String sql = "UPDATE job_position SET title = ?, department_id = ?, grade = ?, "
                + "approved = ?, status = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getTitle());
            ps.setInt(2, p.getDepartmentId());
            ps.setString(3, p.getGrade());
            ps.setBoolean(4, p.isApproved());
            ps.setString(5, p.getStatus());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM job_position WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Validation: same title twice in one department? (excludeId = 0 when adding)
    public boolean titleExists(String title, int departmentId, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM job_position WHERE title = ? AND department_id = ? AND id <> ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setInt(2, departmentId);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Validation: how many employees hold this position?
    public int countEmployees(int positionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM employee WHERE position_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, positionId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private JobPosition map(ResultSet rs) throws SQLException {
        return new JobPosition(rs.getInt("id"), rs.getString("title"),
                rs.getInt("department_id"), rs.getString("grade"),
                rs.getBoolean("approved"), rs.getString("status"));
    }
}
