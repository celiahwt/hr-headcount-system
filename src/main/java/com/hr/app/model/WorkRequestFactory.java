/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

public class WorkRequestFactory {

    public static final String[] TYPES = {
        "HEADCOUNT_VERIFICATION", "ESTABLISHMENT_CHANGE", "DATA_CORRECTION", "REPORT_APPROVAL"
    };

    public static WorkRequest create(String type) {
        switch (type) {
            case "HEADCOUNT_VERIFICATION": return new HeadcountVerificationRequest();
            case "ESTABLISHMENT_CHANGE":   return new EstablishmentChangeRequest();
            case "DATA_CORRECTION":        return new DataCorrectionRequest();
            case "REPORT_APPROVAL":        return new ReportApprovalRequest();
            default: throw new IllegalArgumentException("Unknown request type: " + type);
        }
    }
}