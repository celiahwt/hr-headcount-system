/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */
public class Enterprise {
    private int id;
    private String name;
    private String type; // "HR" or "BUSINESS_OPS"

    public Enterprise() {}

    public Enterprise(int id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    // Lets a JComboBox show the enterprise name (used later for organizations)
    @Override
    public String toString() { return name; }
}
