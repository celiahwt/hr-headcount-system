/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

public class UserAccount {
    private final int id;
    private final String username;
    private final Role role;
    private final int employeeId;
    private final int organizationId;

    public UserAccount(int id, String username, Role role, int employeeId, int organizationId) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.employeeId = employeeId;
        this.organizationId = organizationId;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public int getEmployeeId() { return employeeId; }
    public int getOrganizationId() { return organizationId; }
}
