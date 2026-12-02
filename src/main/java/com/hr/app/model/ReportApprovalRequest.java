/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

public class ReportApprovalRequest extends WorkRequest {
    @Override public String getTypeCode() { return "REPORT_APPROVAL"; }
    @Override public String getTypeLabel() { return "Report Approval"; }
    @Override public String getTargetLabel() { return "Report"; }
    @Override public String getSenderRole() { return "HR_COORDINATOR"; }
    @Override public String getReceiverRole() { return "HR_MANAGER"; }
    @Override public boolean isCrossEnterprise() { return false; }
}
