package com.dgms.mineinspection.dto;

import java.time.LocalDateTime;
import java.util.List;

public class InspectionDetailResponse {

    private Long id;
    private String mine;
    private String inspector;
    private Double gpsLat;
    private Double gpsLng;
    private LocalDateTime timestamp;
    private Integer riskScore;
    private String criticality;
    private String priority;
    private String worstCategory;
    private String estimatedResolutionTime;
    private String stage;
    private String signatureData;
    private String mineType;
    private String inspectionType; // Phase 6
    private String inspectionId;   // Phase 6
    private List<ModuleResultDto> moduleResults;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Integer riskScore) {
        this.riskScore = riskScore;
    }

    public String getCriticality() {
        return criticality;
    }

    public void setCriticality(String criticality) {
        this.criticality = criticality;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getWorstCategory() {
        return worstCategory;
    }

    public void setWorstCategory(String worstCategory) {
        this.worstCategory = worstCategory;
    }

    public String getEstimatedResolutionTime() {
        return estimatedResolutionTime;
    }

    public void setEstimatedResolutionTime(String estimatedResolutionTime) {
        this.estimatedResolutionTime = estimatedResolutionTime;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getSignatureData() {
        return signatureData;
    }

    public void setSignatureData(String signatureData) {
        this.signatureData = signatureData;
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

    public String getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(String inspectionId) {
        this.inspectionId = inspectionId;
    }

    public List<ModuleResultDto> getModuleResults() {
        return moduleResults;
    }

    public void setModuleResults(List<ModuleResultDto> moduleResults) {
        this.moduleResults = moduleResults;
    }
}
