/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;
import javax.swing.JPanel;

/**
 *
 * @author celia_hwt
 */


public class SystemAdminRole extends Role {
    @Override
    public String getDisplayName() { return "System Admin"; }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        return buildPlaceholder("System Admin Dashboard", user,
            "Manage enterprises", "Manage organizations", "Manage admin accounts", "View all work requests");
    }
}
