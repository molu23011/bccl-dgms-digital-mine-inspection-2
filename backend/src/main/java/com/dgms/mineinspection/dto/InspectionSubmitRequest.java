package com.dgms.mineinspection.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class InspectionSubmitRequest {

    @NotBlank
    private String mine;

    @NotBlank
    private String inspector;

    private Double gpsLat;
    private Double gpsLng;

    @NotBlank
    private String timestamp; // ISO-8601 string from the frontend

    // Added for Phase 3: digital signature (base64 PNG data URL). Optional —
    // no @NotBlank, since older/legacy submit calls may not include one.
    // Added for Underground/Opencast support. Optional — if omitted, the service
    // layer defaults to "UNDERGROUND" (matching the entity's own default), so
    // existing callers that don't send this field keep working unchanged.
    private String mineType;

    // Phase 6: optional — if omitted, service layer defaults to MONTHLY.
    private String inspectionType;

    private String signatureData;

    @NotNull
    @NotEmpty
    private List<ModuleResultDto> moduleResults;

    public String getMine() {
        return mine;
    }

    public void setMine(String mine) {
        this.mine = mine;
    }

    public String getInspector() {
        return inspector;
    }

    public void setInspector(String inspector) {
        this.inspector = inspector;
    }

    public Double getGpsLat() {
        return gpsLat;
    }

    public void setGpsLat(Double gpsLat) {
        this.gpsLat = gpsLat;
    }

    public Double getGpsLng() {
        return gpsLng;
    }

    public void setGpsLng(Double gpsLng) {
        this.gpsLng = gpsLng;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getMineType() {
        return mineType;
    }

    public void setMineType(String mineType) {
        this.mineType = mineType;
    }

    public String getInspectionType() {
        return inspectionType;
    }

    public void setInspectionType(String inspectionType) {
        this.inspectionType = inspectionType;
    }

    public String getSignatureData() {
        return signatureData;
    }

    public void setSignatureData(String signatureData) {
        this.signatureData = signatureData;
    }

    public List<ModuleResultDto> getModuleResults() {
        return moduleResults;
    }

    public void setModuleResults(List<ModuleResultDto> moduleResults) {
        this.moduleResults = moduleResults;
    }
}
