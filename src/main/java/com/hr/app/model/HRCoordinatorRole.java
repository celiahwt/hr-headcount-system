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


public class HRCoordinatorRole extends Role {
    @Override
    public String getDisplayName() { return "HR Coordinator"; }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        return buildPlaceholder("HR Coordinator Dashboard", user,
            "Generate headcount and establishment reports", "Send verification requests", "Submit reports for approval");
    }
}