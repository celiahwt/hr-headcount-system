/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

import java.time.LocalDate;

public class Employee {
    private int id;
    private String name;
    private String email;
    private int departmentId;
    private Integer positionId;      // null = no position
    private String employmentType;   // FULL_TIME, PART_TIME, CONTRACT
    private String status;           // ACTIVE, ON_LEAVE, TERMINATED
    private LocalDate hireDate;
    private String departmentName;   // display only (JOIN)
    private String positionTitle;    // display only (JOIN)

    public Employee(int id, String name, String email, int departmentId, Integer positionId,
                    String employmentType, String status, LocalDate hireDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.departmentId = departmentId;
        this.positionId = positionId;
        this.employmentType = employmentType;
        this.status = status;
        this.hireDate = hireDate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getDepartmentId() { return departmentId; }
    public Integer getPositionId() { return positionId; }
    public String getEmploymentType() { return employmentType; }
    public String getStatus() { return status; }
    public LocalDate getHireDate() { return hireDate; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getPositionTitle() { return positionTitle; }
    public void setPositionTitle(String positionTitle) { this.positionTitle = positionTitle; }
}
