/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.dao;

import com.hr.app.db.DBConnection;
import com.hr.app.model.RoleFactory;
import com.hr.app.model.UserAccount;
import com.hr.app.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author celia_hwt
 */
public class UserDAO {

    // Returns the user if the login is correct, or null if not
    public UserAccount authenticate(String username, String password) throws SQLException {
        String sql = "SELECT id, username, role, employee_id, organization_id "
                   + "FROM user_account WHERE username = ? AND password_hash = ? AND active = 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserAccount(
                        rs.getInt("id"),
                        rs.getString("username"),
                        RoleFactory.fromString(rs.getString("role")),
                        rs.getInt("employee_id"),
                        rs.getInt("organization_id"));
                }
                return null;
            }
        }
    }
}