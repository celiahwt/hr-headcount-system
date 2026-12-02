/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hr.app.model;

/**
 *
 * @author celia_hwt
 */

import java.time.LocalDateTime;

public abstract class WorkRequest implements Routable {

    public static final String CREATED = "CREATED";
    public static final String ASSIGNED = "ASSIGNED";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String COMPLETED = "COMPLETED";
    public static final String REJECTED = "REJECTED";

    private int id;
    private String message;
    private String status = CREATED;
    private int senderId;
    private Integer receiverId;
    private LocalDateTime requestDate;
    private LocalDateTime resolveDate;
    private String resolutionNote;
    private Integer reportId;
    private Integer departmentId;
    private Integer positionId;
    private Integer employeeId;
    private String senderName;   // display only
    private String receiverName; // display only
    private String target;       // display only, e.g. "Employee: Kara Novak"

    // Each request type describes itself (polymorphism)
    public abstract String getTypeCode();
    public abstract String getTypeLabel();
    public abstract String getTargetLabel();

    // CREATED -> ASSIGNED -> IN_PROGRESS -> COMPLETED, and REJECTED from any open status
    public static boolean isValidTransition(String from, String to) {
        if (from == null || to == null) return false;
        switch (from) {
            case CREATED:     return to.equals(ASSIGNED) || to.equals(REJECTED);
            case ASSIGNED:    return to.equals(IN_PROGRESS) || to.equals(REJECTED);
            case IN_PROGRESS: return to.equals(COMPLETED) || to.equals(REJECTED);
            default:          return false; // COMPLETED and REJECTED are final
        }
    }

    @Override
    public String toString() { return getTypeLabel(); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }
    public Integer getReceiverId() { return receiverId; }
    public void setReceiverId(Integer receiverId) { this.receiverId = receiverId; }
    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }
    public LocalDateTime getResolveDate() { return resolveDate; }
    public void setResolveDate(LocalDateTime resolveDate) { this.resolveDate = resolveDate; }
    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; }
    public Integer getReportId() { return reportId; }
    public void setReportId(Integer reportId) { this.reportId = reportId; }
    public Integer getDepartmentId() { return departmentId; }
    public void setDepartmentId(Integer departmentId) { this.departmentId = departmentId; }
    public Integer getPositionId() { return positionId; }
    public void setPositionId(Integer positionId) { this.positionId = positionId; }
    public Integer getEmployeeId() { return employeeId; }
    public void setEmployeeId(Integer employeeId) { this.employeeId = employeeId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }
}
