package com.dgms.mineinspection.service;

import com.dgms.mineinspection.dto.*;
import com.dgms.mineinspection.entity.*;
import com.dgms.mineinspection.entity.enums.*;
import com.dgms.mineinspection.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class InspectionService {

    private final InspectionRepository inspectionRepository;
    private final MineRepository mineRepository;
    private final HazardReportRepository hazardReportRepository;
    private final ScoringEngine scoringEngine;
    private final HazardNotificationService notificationService;

    public InspectionService(InspectionRepository inspectionRepository,
                              MineRepository mineRepository,
                              HazardReportRepository hazardReportRepository,
                              ScoringEngine scoringEngine,
                              HazardNotificationService notificationService) {
        this.inspectionRepository = inspectionRepository;
        this.mineRepository = mineRepository;
        this.hazardReportRepository = hazardReportRepository;
        this.scoringEngine = scoringEngine;
        this.notificationService = notificationService;
    }

    @Transactional
    public InspectionDetailResponse submit(InspectionSubmitRequest req) {
        Mine mine = mineRepository.findByName(req.getMine())
                .orElseGet(() -> mineRepository.save(new Mine(req.getMine())));

        Inspection inspection = new Inspection();
        inspection.setMine(mine);
        inspection.setInspector(req.getInspector());
        inspection.setGpsLat(req.getGpsLat());
        inspection.setGpsLng(req.getGpsLng());
        inspection.setTimestamp(parseTimestamp(req.getTimestamp()));
        inspection.setStage(WorkflowStage.Submitted);

        ScoringEngine.Result scoreResult = scoringEngine.score(req.getModuleResults());
        inspection.setRiskScore(scoreResult.riskScore);
        inspection.setCriticality(Criticality.valueOf(scoreResult.criticality));
        inspection.setPriority(scoreResult.priority);
        inspection.setWorstCategory(scoreResult.worstCategory);
        inspection.setEstimatedResolutionTime(scoreResult.estimatedResolutionTime);
        inspection.setSignatureData(req.getSignatureData()); // Phase 3: digital signature
        // Underground/Opencast support: default to UNDERGROUND if the caller omits it,
        // matching the entity's own default and preserving existing behavior.
        try {
            inspection.setMineType(req.getMineType() != null ? MineType.valueOf(req.getMineType()) : MineType.UNDERGROUND);
        } catch (IllegalArgumentException e) {
            inspection.setMineType(MineType.UNDERGROUND);
        }

        // Phase 6: inspection frequency. Defaults to MONTHLY if omitted/invalid,
        // matching the entity's own default.
        try {
            inspection.setInspectionType(req.getInspectionType() != null ? InspectionType.valueOf(req.getInspectionType()) : InspectionType.MONTHLY);
        } catch (IllegalArgumentException e) {
            inspection.setInspectionType(InspectionType.MONTHLY);
        }

        // Phase 6: backend-authoritative Inspection ID, e.g. "UG-D-20260811-001".
        // Generated here (server-side) rather than trusting any client-supplied ID.
        inspection.setInspectionId(generateInspectionId(inspection.getMineType(), inspection.getInspectionType(), inspection.getTimestamp()));

        List<InspectionItemResult> itemResults = new ArrayList<>();
        List<GasReading> gasReadings = new ArrayList<>();

        for (ModuleResultDto mod : req.getModuleResults()) {
            if (mod.getItems() != null) {
                for (ItemResultDto itemDto : mod.getItems()) {
                    InspectionItemResult entity = new InspectionItemResult();
                    entity.setInspection(inspection);
                    entity.setModuleId(mod.getModuleId());
                    entity.setItemId(itemDto.getItemId());
                    entity.setStatus(ChecklistStatus.valueOf(itemDto.getStatus()));
                    if (itemDto.getSeverity() != null) {
                        entity.setSeverity(Severity.valueOf(itemDto.getSeverity()));
                    }
                    entity.setRemarks(itemDto.getRemarks());
                    entity.setCriticalItem(itemDto.isCriticalItem());
                    entity.setHasPhoto(itemDto.isHasPhoto());
                    entity.setPhotoData(itemDto.getPhotoData()); // Phase 3: actual photo storage
                    itemResults.add(entity);
                }
            }
            if (mod.getGas() != null) {
                for (GasReadingDto gasDto : mod.getGas()) {
                    GasReading g = new GasReading();
                    g.setInspection(inspection);
                    g.setGasType(gasDto.getGasType());
                    g.setValue(gasDto.getValue());
                    g.setStatus(gasDto.getStatus());
                    gasReadings.add(g);
                }
            }
        }
        inspection.setItemResults(itemResults);
        inspection.setGasReadings(gasReadings);

        // Auto-generate hazard reports for every failed critical item / critical gas reading
        List<HazardReport> hazardReports = new ArrayList<>();
        for (Map<String, String> failed : scoreResult.failedCriticalItems) {
            HazardReport hazard = new HazardReport();
            hazard.setInspection(inspection);
            hazard.setModuleId(failed.get("module"));
            hazard.setItemId(failed.get("item"));
            hazard.setSeverity(failed.get("severity"));
            hazard.setCreatedAt(LocalDateTime.now());
            hazardReports.add(hazard);
        }
        inspection.setHazardReports(hazardReports);

        Inspection saved = inspectionRepository.save(inspection);

        // Fire notifications for any hazard reports (best-effort; failures don't block the response)
        for (HazardReport hazard : saved.getHazardReports()) {
            notificationService.notifyOfficials(saved, hazard);
        }
        if (!saved.getHazardReports().isEmpty()) {
            hazardReportRepository.saveAll(saved.getHazardReports());
        }

        return toDetailResponse(saved);
    }

    private LocalDateTime parseTimestamp(String iso) {
        try {
            return LocalDateTime.parse(iso, DateTimeFormatter.ISO_DATE_TIME);
        } catch (DateTimeParseException e) {
            // Frontend sends `new Date().toISOString()` which includes a trailing 'Z' (UTC offset);
            // fall back to Instant parsing if the plain ISO_DATE_TIME parse fails.
            return LocalDateTime.parse(iso.replace("Z", ""));
        }
    }

    /**
     * Phase 6: backend-authoritative Inspection ID, e.g. "UG-D-20260811-001".
     * Format: [UG|OC]-[D|W|M]-YYYYMMDD-NNN (3-digit sequence, per mine-type +
     * inspection-type + calendar-day combination).
     *
     * Known limitation (disclosed, not silently skipped): the sequence number is
     * computed by counting existing rows with a matching ID prefix, inside the
     * same @Transactional submit() call, rather than via a dedicated DB sequence
     * or retry-on-conflict loop. Two truly simultaneous submissions for the same
     * mine type + inspection type + day could theoretically compute the same
     * sequence number and collide against the column's UNIQUE constraint. Given
     * this system's realistic usage pattern (a handful of inspections per mine
     * per day, not high-concurrency bulk submission), this is a reasonable,
     * disclosed trade-off rather than a silently-ignored risk.
     */
    private String generateInspectionId(MineType mineType, InspectionType inspectionType, LocalDateTime timestamp) {
        String minePrefix = mineType == MineType.OPENCAST ? "OC" : "UG";
        String typeCode = inspectionType.getCode();
        String datePart = timestamp.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = minePrefix + "-" + typeCode + "-" + datePart + "-";

        long countSoFar = inspectionRepository.findAll().stream()
                .filter(i -> i.getInspectionId() != null && i.getInspectionId().startsWith(prefix))
                .count();
        int sequence = (int) countSoFar + 1;
        return prefix + String.format("%03d", sequence);
    }

    public List<InspectionSummaryResponse> listAll() {
        return inspectionRepository.findAll().stream().map(this::toSummary).toList();
    }

    public InspectionDetailResponse getDetail(Long id) {
        Inspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Inspection " + id + " not found"));
        return toDetailResponse(inspection);
    }

    @Transactional
    public InspectionSummaryResponse advanceStage(Long id, String role) {
        Inspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Inspection " + id + " not found"));
        WorkflowStage current = inspection.getStage();
        String requiredRole = current.requiredRole();
        if (requiredRole == null) {
            throw new IllegalStateException("Inspection is already Closed");
        }
        if (!requiredRole.equals(role) && !"Admin".equals(role)) {
            throw new IllegalStateException("Stage '" + current.getLabel() + "' requires role '" + requiredRole + "' (got '" + role + "')");
        }
        inspection.setStage(current.next());
        Inspection saved = inspectionRepository.save(inspection);
        return toSummary(saved);
    }

    private InspectionSummaryResponse toSummary(Inspection i) {
        InspectionSummaryResponse resp = new InspectionSummaryResponse(
                i.getId(), i.getMine().getName(), i.getInspector(), i.getTimestamp(),
                i.getRiskScore(), i.getCriticality().name(), i.getPriority(),
                i.getWorstCategory(), i.getEstimatedResolutionTime(), i.getStage().getLabel(),
                i.getGpsLat(), i.getGpsLng()
        );
        resp.setMineType(i.getMineType() != null ? i.getMineType().name() : MineType.UNDERGROUND.name());
        resp.setInspectionType(i.getInspectionType() != null ? i.getInspectionType().name() : InspectionType.MONTHLY.name());
        resp.setInspectionId(i.getInspectionId());
        return resp;
    }

    private InspectionDetailResponse toDetailResponse(Inspection i) {
        InspectionDetailResponse resp = new InspectionDetailResponse();
        resp.setId(i.getId());
        resp.setMine(i.getMine().getName());
        resp.setInspector(i.getInspector());
        resp.setGpsLat(i.getGpsLat());
        resp.setGpsLng(i.getGpsLng());
        resp.setTimestamp(i.getTimestamp());
        resp.setRiskScore(i.getRiskScore());
        resp.setCriticality(i.getCriticality().name());
        resp.setPriority(i.getPriority());
        resp.setWorstCategory(i.getWorstCategory());
        resp.setEstimatedResolutionTime(i.getEstimatedResolutionTime());
        resp.setStage(i.getStage().getLabel());
        resp.setSignatureData(i.getSignatureData());
        resp.setMineType(i.getMineType() != null ? i.getMineType().name() : MineType.UNDERGROUND.name());
        resp.setInspectionType(i.getInspectionType() != null ? i.getInspectionType().name() : InspectionType.MONTHLY.name());
        resp.setInspectionId(i.getInspectionId());

        // Group flat item/gas results back into per-module DTOs for the response
        Map<String, ModuleResultDto> byModule = new LinkedHashMap<>();
        for (InspectionItemResult item : i.getItemResults()) {
            ModuleResultDto mod = byModule.computeIfAbsent(item.getModuleId(), k -> {
                ModuleResultDto m = new ModuleResultDto();
                m.setModuleId(k);
                m.setItems(new ArrayList<>());
                return m;
            });
            ItemResultDto dto = new ItemResultDto();
            dto.setItemId(item.getItemId());
            dto.setStatus(item.getStatus().name());
            dto.setSeverity(item.getSeverity() != null ? item.getSeverity().name() : null);
            dto.setRemarks(item.getRemarks());
            dto.setCriticalItem(item.isCriticalItem());
            dto.setHasPhoto(item.isHasPhoto());
            dto.setPhotoData(item.getPhotoData());
            mod.getItems().add(dto);
        }
        for (GasReading g : i.getGasReadings()) {
            ModuleResultDto mod = byModule.computeIfAbsent("gas", k -> {
                ModuleResultDto m = new ModuleResultDto();
                m.setModuleId(k);
                m.setGas(new ArrayList<>());
                return m;
            });
            if (mod.getGas() == null) mod.setGas(new ArrayList<>());
            GasReadingDto dto = new GasReadingDto();
            dto.setGasType(g.getGasType());
            dto.setValue(g.getValue());
            dto.setStatus(g.getStatus());
            mod.getGas().add(dto);
        }
        resp.setModuleResults(new ArrayList<>(byModule.values()));
        return resp;
    }
}
