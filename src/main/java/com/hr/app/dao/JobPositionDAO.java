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
    public List<JobPosition> findByDepartment(int departmentId) throws SQLException {
        List<JobPosition> list = new ArrayList<>();
        String sql = "SELECT id, title, department_id, grade, approved, status "
                + "FROM job_position WHERE department_id = ? ORDER BY title";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new JobPosition(rs.getInt("id"), rs.getString("title"),
                            rs.getInt("department_id"), rs.getString("grade"),
                            rs.getBoolean("approved"), rs.getString("status")));
                }
            }
        }
        return list;
    }
}
