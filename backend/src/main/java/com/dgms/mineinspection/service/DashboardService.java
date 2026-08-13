package com.dgms.mineinspection.service;

import com.dgms.mineinspection.entity.Inspection;
import com.dgms.mineinspection.entity.InspectionItemResult;
import com.dgms.mineinspection.entity.enums.ChecklistStatus;
import com.dgms.mineinspection.entity.enums.Criticality;
import com.dgms.mineinspection.entity.enums.WorkflowStage;
import com.dgms.mineinspection.repository.HazardReportRepository;
import com.dgms.mineinspection.repository.InspectionRepository;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final InspectionRepository inspectionRepository;
    private final HazardReportRepository hazardReportRepository;

    public DashboardService(InspectionRepository inspectionRepository, HazardReportRepository hazardReportRepository) {
        this.inspectionRepository = inspectionRepository;
        this.hazardReportRepository = hazardReportRepository;
    }

    /**
     * Added for Underground/Opencast dashboard filtering. When mineTypeFilter is null/blank,
     * returns every inspection — identical to the previous unconditional findAll() calls,
     * so every method below behaves exactly as before when called without a filter.
     */
    private List<Inspection> loadAll(String mineTypeFilter) {
        List<Inspection> all = inspectionRepository.findAll();
        if (mineTypeFilter == null || mineTypeFilter.isBlank() || "ALL".equalsIgnoreCase(mineTypeFilter)) {
            return all;
        }
        return all.stream()
                .filter(i -> i.getMineType() != null && i.getMineType().name().equalsIgnoreCase(mineTypeFilter))
                .toList();
    }

    public Map<String, Object> stats() { return stats(null); }

    public Map<String, Object> stats(String mineType) {
        List<Inspection> all = loadAll(mineType);
        int total = all.size();
        int criticalHazards = (int) all.stream().filter(i -> i.getCriticality() == Criticality.Critical).count();
        int pendingHazards = (int) all.stream()
                .filter(i -> i.getCriticality() == Criticality.Critical && i.getStage() != WorkflowStage.Closed)
                .count();
        int open = (int) all.stream().filter(i -> i.getStage() != WorkflowStage.Closed).count();
        int completed = (int) all.stream().filter(i -> i.getStage() == WorkflowStage.Closed).count();

        long totalItems = 0, filledItems = 0;
        for (Inspection i : all) {
            for (InspectionItemResult item : i.getItemResults()) {
                totalItems++;
                if (item.getStatus() != null) filledItems++;
            }
        }
        int completionPct = totalItems > 0 ? Math.round((filledItems / (float) totalItems) * 100) : 0;

        // Added for the enterprise dashboard's Gas Alerts and Risk Index KPI cards.
        // Purely additive: existing keys below are unchanged.
        int gasAlerts = 0;
        double riskSum = 0;
        for (Inspection i : all) {
            for (var gas : i.getGasReadings()) {
                if ("Warning".equals(gas.getStatus()) || "Critical".equals(gas.getStatus())) gasAlerts++;
            }
            riskSum += i.getRiskScore() == null ? 0 : i.getRiskScore();
        }
        int avgRiskScore = total > 0 ? (int) Math.round(riskSum / total) : 0;

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("inspectionCompletionPct", completionPct);
        m.put("criticalHazards", criticalHazards);
        m.put("pendingHazards", pendingHazards);
        m.put("openInspections", open);
        m.put("completedInspections", completed);
        m.put("critCount", (int) all.stream().filter(i -> i.getCriticality() == Criticality.Critical).count());
        m.put("highCount", (int) all.stream().filter(i -> i.getCriticality() == Criticality.High).count());
        m.put("medCount", (int) all.stream().filter(i -> i.getCriticality() == Criticality.Medium).count());
        m.put("lowCount", (int) all.stream().filter(i -> i.getCriticality() == Criticality.Low).count());
        m.put("gasAlerts", gasAlerts);
        m.put("avgRiskScore", avgRiskScore);
        return m;
    }

    /**
     * Added for the enterprise dashboard's "Daily Inspection Trend" chart.
     * New method + new endpoint only — does not modify any existing method.
     */
    public List<Map<String, Object>> daily() { return daily(null); }

    public List<Map<String, Object>> daily(String mineType) {
        List<Inspection> all = loadAll(mineType);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Map<String, Integer> counts = new TreeMap<>();
        java.time.LocalDate cutoff = java.time.LocalDate.now().minusDays(13);
        for (Inspection i : all) {
            java.time.LocalDate day = i.getTimestamp().toLocalDate();
            if (day.isBefore(cutoff)) continue;
            counts.merge(day.format(fmt), 1, Integer::sum);
        }
        // fill in zero-count days so the chart shows a continuous 14-day trend
        List<Map<String, Object>> result = new ArrayList<>();
        for (int d = 13; d >= 0; d--) {
            java.time.LocalDate day = java.time.LocalDate.now().minusDays(d);
            String key = day.format(fmt);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("day", key);
            row.put("inspections", counts.getOrDefault(key, 0));
            result.add(row);
        }
        return result;
    }

    public List<Map<String, Object>> mineWise() { return mineWise(null); }

    public List<Map<String, Object>> mineWise(String mineType) {
        List<Inspection> all = loadAll(mineType);
        Map<String, Integer> fails = new LinkedHashMap<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Inspection i : all) {
            String mine = i.getMine().getName();
            counts.merge(mine, 1, Integer::sum);
            long failCount = i.getItemResults().stream().filter(r -> r.getStatus() == ChecklistStatus.Fail).count();
            fails.merge(mine, (int) failCount, Integer::sum);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (String mine : fails.keySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("mine", mine);
            row.put("fails", fails.get(mine));
            row.put("inspections", counts.get(mine));
            result.add(row);
        }
        return result;
    }

    public List<Map<String, Object>> categoryWise() { return categoryWise(null); }

    public List<Map<String, Object>> categoryWise(String mineType) {
        List<Inspection> all = loadAll(mineType);
        Map<String, Integer> fails = new LinkedHashMap<>();
        for (Inspection i : all) {
            for (InspectionItemResult item : i.getItemResults()) {
                if (item.getStatus() == ChecklistStatus.Fail) {
                    fails.merge(item.getModuleId(), 1, Integer::sum);
                }
            }
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Integer> e : fails.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("module", e.getKey());
            row.put("fails", e.getValue());
            result.add(row);
        }
        return result;
    }

    public List<Map<String, Object>> monthly() { return monthly(null); }

    public List<Map<String, Object>> monthly(String mineType) {
        List<Inspection> all = loadAll(mineType);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");
        Map<String, Integer> inspCounts = new TreeMap<>();
        Map<String, Integer> hazardCounts = new TreeMap<>();
        Map<String, List<Integer>> riskScores = new TreeMap<>();

        for (Inspection i : all) {
            String key = i.getTimestamp().format(fmt);
            inspCounts.merge(key, 1, Integer::sum);
            riskScores.computeIfAbsent(key, k -> new ArrayList<>()).add(i.getRiskScore());
            if (i.getCriticality() == Criticality.Critical) hazardCounts.merge(key, 1, Integer::sum);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (String month : inspCounts.keySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("month", month);
            row.put("inspections", inspCounts.get(month));
            row.put("hazards", hazardCounts.getOrDefault(month, 0));
            List<Integer> scores = riskScores.get(month);
            double avg = scores.stream().mapToInt(Integer::intValue).average().orElse(0);
            row.put("avgRisk", Math.round(avg));
            result.add(row);
        }
        return result;
    }

    public List<Map<String, Object>> heatmap() { return heatmap(null); }

    public List<Map<String, Object>> heatmap(String mineType) {
        List<Inspection> all = loadAll(mineType);
        Map<String, Integer> cellFails = new LinkedHashMap<>();
        for (Inspection i : all) {
            String mine = i.getMine().getName();
            for (InspectionItemResult item : i.getItemResults()) {
                if (item.getStatus() == ChecklistStatus.Fail) {
                    String key = mine + "|" + item.getModuleId();
                    cellFails.merge(key, 1, Integer::sum);
                }
            }
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Integer> e : cellFails.entrySet()) {
            String[] parts = e.getKey().split("\\|", 2);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("mine", parts[0]);
            row.put("module", parts[1]);
            row.put("fails", e.getValue());
            result.add(row);
        }
        return result;
    }

    /**
     * Added for Phase 2B's Gas Analysis chart. Real per-gas-type breakdown of
     * Safe/Warning/Critical readings across all inspections. New method only —
     * does not change stats(), mineWise(), categoryWise(), monthly(), or heatmap().
     */
    public List<Map<String, Object>> gasAnalysis() { return gasAnalysis(null); }

    public List<Map<String, Object>> gasAnalysis(String mineType) {
        List<Inspection> all = loadAll(mineType);
        // gasType -> [safeCount, warningCount, criticalCount]
        Map<String, int[]> counts = new LinkedHashMap<>();
        for (Inspection i : all) {
            for (var gas : i.getGasReadings()) {
                if (gas.getGasType() == null) continue;
                int[] arr = counts.computeIfAbsent(gas.getGasType(), k -> new int[3]);
                if ("Safe".equals(gas.getStatus())) arr[0]++;
                else if ("Warning".equals(gas.getStatus())) arr[1]++;
                else if ("Critical".equals(gas.getStatus())) arr[2]++;
            }
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, int[]> e : counts.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("gasType", e.getKey());
            row.put("safe", e.getValue()[0]);
            row.put("warning", e.getValue()[1]);
            row.put("critical", e.getValue()[2]);
            result.add(row);
        }
        return result;
    }
}
