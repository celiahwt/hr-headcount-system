/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

public class UserRow {
    private int id;
    private String username;
    private String role;
    private Integer organizationId;   // null = no organization
    private String organizationName;  // from a JOIN, display only
    private boolean active;

    public UserRow(int id, String username, String role,
                   Integer organizationId, String organizationName, boolean active) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.organizationId = organizationId;
        this.organizationName = organizationName;
        this.active = active;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public Integer getOrganizationId() { return organizationId; }
    public String getOrganizationName() { return organizationName; }
    public boolean isActive() { return active; }
}
