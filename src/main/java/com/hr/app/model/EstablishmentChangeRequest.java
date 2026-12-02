/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

public class EstablishmentChangeRequest extends WorkRequest {
    @Override public String getTypeCode() { return "ESTABLISHMENT_CHANGE"; }
    @Override public String getTypeLabel() { return "Establishment Change"; }
    @Override public String getTargetLabel() { return "Position"; }
    @Override public String getSenderRole() { return "DEPT_COORDINATOR"; }
    @Override public String getReceiverRole() { return "HR_MANAGER"; }
    @Override public boolean isCrossEnterprise() { return true; }
}
