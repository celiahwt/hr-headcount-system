/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

public class HeadcountVerificationRequest extends WorkRequest {
    @Override public String getTypeCode() { return "HEADCOUNT_VERIFICATION"; }
    @Override public String getTypeLabel() { return "Headcount Verification"; }
    @Override public String getTargetLabel() { return "Department"; }
    @Override public String getSenderRole() { return "HR_COORDINATOR"; }
    @Override public String getReceiverRole() { return "DEPT_COORDINATOR"; }
    @Override public boolean isCrossEnterprise() { return true; }
}