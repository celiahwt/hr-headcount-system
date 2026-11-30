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
import com.hr.app.model.Organization;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrganizationDAO {

    // READ all (JOIN to get the enterprise name for display)
    public List<Organization> findAll() throws SQLException {
        List<Organization> list = new ArrayList<>();
        String sql = "SELECT o.id, o.name, o.type, o.enterprise_id, e.name AS enterprise_name "
                + "FROM organization o JOIN enterprise e ON o.enterprise_id = e.id "
                + "ORDER BY o.id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Organization o = new Organization(rs.getInt("id"), rs.getString("name"),
                        rs.getString("type"), rs.getInt("enterprise_id"));
                o.setEnterpriseName(rs.getString("enterprise_name"));
                list.add(o);
            }
        }
        return list;
    }

    // CREATE
    public void insert(Organization o) throws SQLException {
        String sql = "INSERT INTO organization (name, type, enterprise_id) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getName());
            ps.setString(2, o.getType());
            ps.setInt(3, o.getEnterpriseId());
            ps.executeUpdate();
        }
    }

    // UPDATE
    public void update(Organization o) throws SQLException {
        String sql = "UPDATE organization SET name = ?, type = ?, enterprise_id = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getName());
            ps.setString(2, o.getType());
            ps.setInt(3, o.getEnterpriseId());
            ps.setInt(4, o.getId());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM organization WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Validation: duplicate name inside the same enterprise (excludeId = 0 when adding)
    public boolean nameExists(String name, int enterpriseId, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM organization WHERE name = ? AND enterprise_id = ? AND id <> ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, enterpriseId);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Validation: how many user accounts belong to this organization?
    public int countUsers(int organizationId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user_account WHERE organization_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, organizationId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
