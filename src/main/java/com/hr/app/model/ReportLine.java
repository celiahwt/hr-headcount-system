/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

public class ReportLine {
    private final int departmentId;
    private final String departmentName;
    private final int headcount;      // employees ACTIVE or ON_LEAVE
    private final int establishment;  // approved, non-frozen positions

    public ReportLine(int departmentId, String departmentName, int headcount, int establishment) {
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.headcount = headcount;
        this.establishment = establishment;
    }

    public int getDepartmentId() { return departmentId; }
    public String getDepartmentName() { return departmentName; }
    public int getHeadcount() { return headcount; }
    public int getEstablishment() { return establishment; }

    // Negative = over-establishment
    public int getVacancy() { return establishment - headcount; }
}