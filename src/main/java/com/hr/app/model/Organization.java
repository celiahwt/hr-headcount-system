/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author celia_hwt
 */
package com.hr.app.model;

public class Organization {
    private int id;
    private String name;
    private String type;        // HR_RECORDS, WORKFORCE_REPORTING or DEPARTMENT
    private int enterpriseId;
    private String enterpriseName; // filled by a JOIN, used for display only

    public Organization() {}

    public Organization(int id, String name, String type, int enterpriseId) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.enterpriseId = enterpriseId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getEnterpriseId() { return enterpriseId; }
    public void setEnterpriseId(int enterpriseId) { this.enterpriseId = enterpriseId; }
    public String getEnterpriseName() { return enterpriseName; }
    public void setEnterpriseName(String enterpriseName) { this.enterpriseName = enterpriseName; }

    @Override
    public String toString() { return name; }
}
