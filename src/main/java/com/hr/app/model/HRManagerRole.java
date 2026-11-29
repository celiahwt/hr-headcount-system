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


public class HRManagerRole extends Role {
    @Override
    public String getDisplayName() { return "HR Manager"; }

    @Override
    public JPanel createWorkArea(UserAccount user) {
        return buildPlaceholder("HR Manager Dashboard", user,
            "Manage employees and positions", "Approve establishment changes", "Approve and publish reports");
    }
}
