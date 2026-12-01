/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

public class JobPosition {
    private int id;
    private String title;
    private int departmentId;
    private String grade;      // can be null
    private boolean approved;
    private String status;     // FILLED, VACANT or FROZEN
    private String departmentName; // display only

    public JobPosition(int id, String title, int departmentId, String grade,
                       boolean approved, String status) {
        this.id = id;
        this.title = title;
        this.departmentId = departmentId;
        this.grade = grade;
        this.approved = approved;
        this.status = status;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public int getDepartmentId() { return departmentId; }
    public String getGrade() { return grade; }
    public boolean isApproved() { return approved; }
    public String getStatus() { return status; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    @Override
    public String toString() { return title; }
}
