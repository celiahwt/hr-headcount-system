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

public class DeptCoordinatorRole extends Role {
    @Override
    public String getDisplayName() { return "Department Coordinator"; }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        return buildPlaceholder("Department Coordinator Dashboard", user,
            "Confirm department headcount", "Request establishment changes", "Request data corrections");
    }
}
