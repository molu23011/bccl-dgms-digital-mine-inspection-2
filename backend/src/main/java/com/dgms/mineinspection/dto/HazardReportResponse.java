package com.dgms.mineinspection.dto;

import java.time.LocalDateTime;

/**
 * Added for Phase 2B: Notification Center + Hazard Timeline.
 * Read-only projection of HazardReport, joined with a few fields from its
 * parent Inspection for display context (mine name, current workflow stage).
 */
public class HazardReportResponse {

    private Long id;
    private Long inspectionId;
    private String mine;
    private String moduleId;
    private String itemId;
    private String severity;
    private LocalDateTime createdAt;
    private boolean officialsNotified;
    private String notificationStatus;
    private String inspectionStage;

    public HazardReportResponse() {
    }

    public HazardReportResponse(Long id, Long inspectionId, String mine, String moduleId, String itemId,
                                 String severity, LocalDateTime createdAt, boolean officialsNotified,
                                 String notificationStatus, String inspectionStage) {
        this.id = id;
        this.inspectionId = inspectionId;
        this.mine = mine;
        this.moduleId = moduleId;
        this.itemId = itemId;
        this.severity = severity;
        this.createdAt = createdAt;
        this.officialsNotified = officialsNotified;
        this.notificationStatus = notificationStatus;
        this.inspectionStage = inspectionStage;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getInspectionId() { return inspectionId; }
    public void setInspectionId(Long inspectionId) { this.inspectionId = inspectionId; }

    public String getMine() { return mine; }
    public void setMine(String mine) { this.mine = mine; }

    public String getModuleId() { return moduleId; }
    public void setModuleId(String moduleId) { this.moduleId = moduleId; }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isOfficialsNotified() { return officialsNotified; }
    public void setOfficialsNotified(boolean officialsNotified) { this.officialsNotified = officialsNotified; }

    public String getNotificationStatus() { return notificationStatus; }
    public void setNotificationStatus(String notificationStatus) { this.notificationStatus = notificationStatus; }

    public String getInspectionStage() { return inspectionStage; }
    public void setInspectionStage(String inspectionStage) { this.inspectionStage = inspectionStage; }
}
