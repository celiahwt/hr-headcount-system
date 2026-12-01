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
import com.hr.app.model.UserRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class UserAdminDAO {

    // READ all (LEFT JOIN because organization_id can be NULL)
    public List<UserRow> findAll() throws SQLException {
        List<UserRow> list = new ArrayList<>();
        String sql = "SELECT u.id, u.username, u.role, u.organization_id, "
                + "o.name AS org_name, u.active "
                + "FROM user_account u LEFT JOIN organization o ON u.organization_id = o.id "
                + "ORDER BY u.id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int orgId = rs.getInt("organization_id");
                Integer org = rs.wasNull() ? null : orgId;
                list.add(new UserRow(rs.getInt("id"), rs.getString("username"),
                        rs.getString("role"), org, rs.getString("org_name"),
                        rs.getBoolean("active")));
            }
        }
        return list;
    }

    // CREATE (passwordHash is already hashed)
    public void insert(String username, String passwordHash, String role,
                       Integer organizationId, boolean active) throws SQLException {
        String sql = "INSERT INTO user_account (username, password_hash, role, organization_id, active) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, role);
            if (organizationId == null) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, organizationId);
            ps.setBoolean(5, active);
            ps.executeUpdate();
        }
    }

    // UPDATE (newPasswordHash == null means "keep the old password")
    public void update(int id, String username, String newPasswordHash, String role,
                       Integer organizationId, boolean active) throws SQLException {
        String sql = (newPasswordHash == null)
                ? "UPDATE user_account SET username = ?, role = ?, organization_id = ?, active = ? WHERE id = ?"
                : "UPDATE user_account SET username = ?, role = ?, organization_id = ?, active = ?, password_hash = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, role);
            if (organizationId == null) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, organizationId);
            ps.setBoolean(4, active);
            if (newPasswordHash == null) {
                ps.setInt(5, id);
            } else {
                ps.setString(5, newPasswordHash);
                ps.setInt(6, id);
            }
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM user_account WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Validation: is the username taken by another account? (excludeId = 0 when adding)
    public boolean usernameExists(String username, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user_account WHERE username = ? AND id <> ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}
