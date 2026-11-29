/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */
public class RoleFactory {
    public static Role fromString(String roleName) {
        switch (roleName) {
            case "SYSTEM_ADMIN":     return new SystemAdminRole();
            case "HR_MANAGER":       return new HRManagerRole();
            case "HR_COORDINATOR":   return new HRCoordinatorRole();
            case "DEPT_COORDINATOR": return new DeptCoordinatorRole();
            default: throw new IllegalArgumentException("Unknown role: " + roleName);
        }
    }
}
