package com.dgms.mineinspection.entity;

import com.dgms.mineinspection.entity.enums.Criticality;
import com.dgms.mineinspection.entity.enums.InspectionType;
import com.dgms.mineinspection.entity.enums.MineType;
import com.dgms.mineinspection.entity.enums.WorkflowStage;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "inspection")
public class Inspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mine_id", nullable = false)
    private Mine mine;

    @Column(nullable = false, length = 150)
    private String inspector;

    private Double gpsLat;
    private Double gpsLng;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private Integer riskScore = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Criticality criticality = Criticality.Low;

    @Column(length = 40)
    private String priority;

    @Column(length = 100)
    private String worstCategory;

    @Column(length = 60)
    private String estimatedResolutionTime;

    // Added for Phase 3: digital signature capture. Stored as a base64-encoded PNG
    // data URL (same format the browser's canvas.toDataURL() produces). Nullable —
    // older/legacy submissions simply won't have one.
    @Column(columnDefinition = "LONGTEXT")
    private String signatureData;

    // Added to support both Underground and Opencast inspections. Defaults to
    // UNDERGROUND so existing rows (created before this column existed) and any
    // caller that doesn't set it explicitly keep behaving exactly as before.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'UNDERGROUND'")
    private MineType mineType = MineType.UNDERGROUND;

    // Phase 6: inspection frequency. Defaults to MONTHLY for existing rows created
    // before this column existed — they were full checklists covering every module,
    // the closest semantic match among DAILY/WEEKLY/MONTHLY. columnDefinition carries
    // an explicit SQL-level DEFAULT so Hibernate's ddl-auto=update can safely
    // ALTER TABLE ADD COLUMN ... NOT NULL against a table that already has rows —
    // the Java-side field initializer alone only covers newly-constructed objects,
    // not the SQL migration of pre-existing data.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'MONTHLY'")
    private InspectionType inspectionType = InspectionType.MONTHLY;

    // Phase 6: backend-generated unique ID, e.g. "UG-D-20260811-001". Nullable at the
    // column level (existing pre-Phase-6 rows won't have one) but always populated by
    // InspectionService for every new submission going forward.
    @Column(length = 40, unique = true)
    private String inspectionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkflowStage stage = WorkflowStage.Submitted;

    @OneToMany(mappedBy = "inspection", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<InspectionItemResult> itemResults = new ArrayList<>();

    @OneToMany(mappedBy = "inspection", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<GasReading> gasReadings = new ArrayList<>();

    @OneToMany(mappedBy = "inspection", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<HazardReport> hazardReports = new ArrayList<>();

    public Inspection() {
    }

    // ---- Getters / setters ----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Mine getMine() {
        return mine;
    }

    public void setMine(Mine mine) {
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

    public Criticality getCriticality() {
        return criticality;
    }

    public void setCriticality(Criticality criticality) {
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

    public String getSignatureData() {
        return signatureData;
    }

    public void setSignatureData(String signatureData) {
        this.signatureData = signatureData;
    }

    public MineType getMineType() {
        return mineType;
    }

    public void setMineType(MineType mineType) {
        this.mineType = mineType;
    }

    public InspectionType getInspectionType() {
        return inspectionType;
    }

    public void setInspectionType(InspectionType inspectionType) {
        this.inspectionType = inspectionType;
    }

    public String getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(String inspectionId) {
        this.inspectionId = inspectionId;
    }

    public WorkflowStage getStage() {
        return stage;
    }

    public void setStage(WorkflowStage stage) {
        this.stage = stage;
    }

    public List<InspectionItemResult> getItemResults() {
        return itemResults;
    }

    public void setItemResults(List<InspectionItemResult> itemResults) {
        this.itemResults = itemResults;
    }

    public List<GasReading> getGasReadings() {
        return gasReadings;
    }

    public void setGasReadings(List<GasReading> gasReadings) {
        this.gasReadings = gasReadings;
    }

    public List<HazardReport> getHazardReports() {
        return hazardReports;
    }

    public void setHazardReports(List<HazardReport> hazardReports) {
        this.hazardReports = hazardReports;
    }
}
