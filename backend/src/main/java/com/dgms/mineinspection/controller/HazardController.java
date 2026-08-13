package com.dgms.mineinspection.controller;

import com.dgms.mineinspection.dto.HazardReportResponse;
import com.dgms.mineinspection.entity.HazardReport;
import com.dgms.mineinspection.repository.HazardReportRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

/**
 * Added for Phase 2B (Notification Center + Hazard Timeline).
 * New controller, new route only — does not touch InspectionController or any existing endpoint.
 */
@RestController
@RequestMapping("/api/hazards")
public class HazardController {

    private final HazardReportRepository hazardReportRepository;

    public HazardController(HazardReportRepository hazardReportRepository) {
        this.hazardReportRepository = hazardReportRepository;
    }

    @GetMapping
    public List<HazardReportResponse> listAll() {
        List<HazardReport> all = hazardReportRepository.findAll();
        return all.stream()
                .map(h -> new HazardReportResponse(
                        h.getId(),
                        h.getInspection().getId(),
                        h.getInspection().getMine().getName(),
                        h.getModuleId(),
                        h.getItemId(),
                        h.getSeverity(),
                        h.getCreatedAt(),
                        h.isOfficialsNotified(),
                        h.getNotificationStatus(),
                        h.getInspection().getStage().getLabel()
                ))
                .sorted(Comparator.comparing(HazardReportResponse::getCreatedAt).reversed())
                .toList();
    }
}
