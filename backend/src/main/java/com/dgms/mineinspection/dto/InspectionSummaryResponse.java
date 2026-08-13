package com.dgms.mineinspection.dto;

import java.time.LocalDateTime;

public class InspectionSummaryResponse {

    private Long id;
    private String mine;
    private String inspector;
    private LocalDateTime timestamp;
    private Integer riskScore;
    private String criticality;
    private String priority;
    private String worstCategory;
    private String estimatedResolutionTime;
    private String stage;
    private Double gpsLat;  // added for the enterprise UI's Leaflet hazard map — additive only
    private Double gpsLng;  // added for the enterprise UI's Leaflet hazard map — additive only
    private String mineType; // added for Underground/Opencast support — set via setter, no constructor change needed
    private String inspectionType; // Phase 6
    private String inspectionId;   // Phase 6

    public InspectionSummaryResponse() {
    }

    // Original constructor kept exactly as-is so any existing call site keeps compiling unchanged.
    public InspectionSummaryResponse(Long id, String mine, String inspector, LocalDateTime timestamp,
                                      Integer riskScore, String criticality, String priority,
                                      String worstCategory, String estimatedResolutionTime, String stage) {
        this.id = id;
        this.mine = mine;
        this.inspector = inspector;
        this.timestamp = timestamp;
        this.riskScore = riskScore;
        this.criticality = criticality;
        this.priority = priority;
        this.worstCategory = worstCategory;
        this.estimatedResolutionTime = estimatedResolutionTime;
        this.stage = stage;
    }

    // New overload used by InspectionService — old constructor above is untouched/still valid.
    public InspectionSummaryResponse(Long id, String mine, String inspector, LocalDateTime timestamp,
                                      Integer riskScore, String criticality, String priority,
                                      String worstCategory, String estimatedResolutionTime, String stage,
                                      Double gpsLat, Double gpsLng) {
        this(id, mine, inspector, timestamp, riskScore, criticality, priority, worstCategory, estimatedResolutionTime, stage);
        this.gpsLat = gpsLat;
        this.gpsLng = gpsLng;
    }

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
}
