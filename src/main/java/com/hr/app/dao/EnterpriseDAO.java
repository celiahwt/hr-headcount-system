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
import com.hr.app.model.Enterprise;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EnterpriseDAO {

    // READ all
    public List<Enterprise> findAll() throws SQLException {
        List<Enterprise> list = new ArrayList<>();
        String sql = "SELECT id, name, type FROM enterprise ORDER BY id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Enterprise(rs.getInt("id"), rs.getString("name"), rs.getString("type")));
            }
        }
        return list;
    }

    // CREATE
    public void insert(Enterprise e) throws SQLException {
        String sql = "INSERT INTO enterprise (name, type) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getName());
            ps.setString(2, e.getType());
            ps.executeUpdate();
        }
    }

    // UPDATE
    public void update(Enterprise e) throws SQLException {
        String sql = "UPDATE enterprise SET name = ?, type = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getName());
            ps.setString(2, e.getType());
            ps.setInt(3, e.getId());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM enterprise WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Validation helper: is this name already used by a different enterprise?
    // Pass excludeId = 0 when adding a new one.
    public boolean nameExists(String name, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM enterprise WHERE name = ? AND id <> ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Validation helper: how many organizations belong to this enterprise?
    public int countOrganizations(int enterpriseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM organization WHERE enterprise_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, enterpriseId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
