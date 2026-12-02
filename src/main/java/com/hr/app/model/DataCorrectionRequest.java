/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

public class DataCorrectionRequest extends WorkRequest {
    @Override public String getTypeCode() { return "DATA_CORRECTION"; }
    @Override public String getTypeLabel() { return "Data Correction"; }
    @Override public String getTargetLabel() { return "Employee"; }
    @Override public String getSenderRole() { return "DEPT_COORDINATOR"; }
    @Override public String getReceiverRole() { return "HR_COORDINATOR"; }
    @Override public boolean isCrossEnterprise() { return true; }
}
