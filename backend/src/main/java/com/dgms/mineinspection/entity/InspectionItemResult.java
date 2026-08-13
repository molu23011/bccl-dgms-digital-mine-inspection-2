package com.dgms.mineinspection.entity;

import com.dgms.mineinspection.entity.enums.ChecklistStatus;
import com.dgms.mineinspection.entity.enums.Severity;
import jakarta.persistence.*;

@Entity
@Table(name = "inspection_item_result")
public class InspectionItemResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "inspection_id", nullable = false)
    private Inspection inspection;

    @Column(nullable = false, length = 60)
    private String moduleId;

    @Column(nullable = false, length = 60)
    private String itemId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChecklistStatus status;

    @Enumerated(EnumType.STRING)
    private Severity severity;

    @Column(length = 1000)
    private String remarks;

    @Column(nullable = false)
    private boolean isCriticalItem;

    @Column(nullable = false)
    private boolean hasPhoto;

    // Added for Phase 3: actual photo storage (base64-encoded thumbnail data URL,
    // same format the frontend already compresses photos to before this change).
    @Column(columnDefinition = "LONGTEXT")
    private String photoData;

    public InspectionItemResult() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Inspection getInspection() {
        return inspection;
    }

    public void setInspection(Inspection inspection) {
        this.inspection = inspection;
    }

    public String getModuleId() {
        return moduleId;
    }

    public void setModuleId(String moduleId) {
        this.moduleId = moduleId;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public ChecklistStatus getStatus() {
        return status;
    }

    public void setStatus(ChecklistStatus status) {
        this.status = status;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public boolean isCriticalItem() {
        return isCriticalItem;
    }

    public void setCriticalItem(boolean criticalItem) {
        isCriticalItem = criticalItem;
    }

    public boolean isHasPhoto() {
        return hasPhoto;
    }

    public void setHasPhoto(boolean hasPhoto) {
        this.hasPhoto = hasPhoto;
    }

    public String getPhotoData() {
        return photoData;
    }

    public void setPhotoData(String photoData) {
        this.photoData = photoData;
    }
}
