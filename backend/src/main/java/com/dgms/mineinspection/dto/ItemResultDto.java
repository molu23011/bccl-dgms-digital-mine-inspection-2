package com.dgms.mineinspection.dto;

public class ItemResultDto {

    private String itemId;
    private String status; // Pass | Fail | NA
    private String severity; // Low | Medium | High | Critical (only meaningful when status = Fail)
    private String remarks;
    private boolean isCriticalItem;
    private boolean hasPhoto;

    // Added for Phase 3: actual photo data (base64), not just the hasPhoto flag.
    private String photoData;

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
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
