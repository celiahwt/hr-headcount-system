/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

public class Department {
    private int id;
    private String name;
    private int organizationId;

    public Department(int id, String name, int organizationId) {
        this.id = id;
        this.name = name;
        this.organizationId = organizationId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getOrganizationId() { return organizationId; }

    @Override
    public String toString() { return name; }
}
