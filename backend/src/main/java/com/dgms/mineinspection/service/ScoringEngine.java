package com.dgms.mineinspection.service;

import com.dgms.mineinspection.dto.GasReadingDto;
import com.dgms.mineinspection.dto.ItemResultDto;
import com.dgms.mineinspection.dto.ModuleResultDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Rule-based hazard scoring engine ("AI hazard scoring" per the project spec).
 * Deliberately transparent/auditable rather than a black-box model -- every
 * score can be traced back to which checklist items failed and at what severity,
 * which matters for a safety-compliance context.
 *
 * This is a direct, carefully cross-checked port of the logic originally
 * prototyped and unit-tested in JavaScript (scoring_engine.js) earlier in this
 * project -- the weights, thresholds and control flow are identical.
 */
@Component
public class ScoringEngine {

    private static final Map<String, Integer> SEVERITY_WEIGHT = Map.of(
            "Low", 1, "Medium", 2, "High", 3, "Critical", 5
    );

    public static class Result {
        public int riskScore;
        public String criticality;
        public boolean anyCriticalFail;
        public List<Map<String, String>> failedCriticalItems = new ArrayList<>();
        public String worstCategory;
        public String priority;
        public String estimatedResolutionTime;
    }

    public Result score(List<ModuleResultDto> moduleResults) {
        int totalWeight = 0;
        int maxPossible = 0;
        boolean anyCriticalFail = false;
        List<Map<String, String>> failedCriticalItems = new ArrayList<>();
        Map<String, Integer> categoryFailCounts = new LinkedHashMap<>();

        for (ModuleResultDto mod : moduleResults) {
            if (mod.getItems() != null) {
                for (ItemResultDto item : mod.getItems()) {
                    maxPossible += SEVERITY_WEIGHT.get("Critical");
                    if ("Fail".equals(item.getStatus())) {
                        String sev = item.getSeverity() != null ? item.getSeverity() : "Medium";
                        int w = SEVERITY_WEIGHT.getOrDefault(sev, 2);
                        totalWeight += w;
                        categoryFailCounts.merge(mod.getModuleId(), 1, Integer::sum);
                        if (item.isCriticalItem()) {
                            anyCriticalFail = true;
                            Map<String, String> entry = new LinkedHashMap<>();
                            entry.put("module", mod.getModuleId());
                            entry.put("item", item.getItemId());
                            entry.put("severity", sev);
                            failedCriticalItems.add(entry);
                        }
                    }
                }
            }
            if (mod.getGas() != null) {
                for (GasReadingDto gas : mod.getGas()) {
                    maxPossible += SEVERITY_WEIGHT.get("Critical");
                    String status = gas.getStatus();
                    if ("Warning".equals(status)) {
                        totalWeight += SEVERITY_WEIGHT.get("Medium");
                        categoryFailCounts.merge("gas", 1, Integer::sum);
                    } else if ("Critical".equals(status)) {
                        totalWeight += SEVERITY_WEIGHT.get("Critical");
                        anyCriticalFail = true;
                        categoryFailCounts.merge("gas", 1, Integer::sum);
                        Map<String, String> entry = new LinkedHashMap<>();
                        entry.put("module", "gas");
                        entry.put("item", gas.getGasType());
                        entry.put("severity", "Critical");
                        failedCriticalItems.add(entry);
                    }
                }
            }
        }

        int riskScore = maxPossible > 0 ? Math.round((totalWeight / (float) maxPossible) * 100) : 0;

        String criticality;
        if (anyCriticalFail || riskScore >= 60) criticality = "Critical";
        else if (riskScore >= 30) criticality = "High";
        else if (riskScore >= 12) criticality = "Medium";
        else criticality = "Low";

        String worstCategory = null;
        int worstCount = 0;
        for (Map.Entry<String, Integer> e : categoryFailCounts.entrySet()) {
            if (e.getValue() > worstCount) {
                worstCount = e.getValue();
                worstCategory = e.getKey();
            }
        }

        String priority;
        switch (criticality) {
            case "Critical": priority = "P1 - Immediate"; break;
            case "High": priority = "P2 - Same Day"; break;
            case "Medium": priority = "P3 - Within 3 Days"; break;
            default: priority = "P4 - Routine";
        }

        String resolutionTime;
        switch (criticality) {
            case "Critical": resolutionTime = "Immediate (< 2 hrs)"; break;
            case "High": resolutionTime = "Within 24 hrs"; break;
            case "Medium": resolutionTime = "Within 3 days"; break;
            default: resolutionTime = "Within 15 days";
        }

        Result result = new Result();
        result.riskScore = riskScore;
        result.criticality = criticality;
        result.anyCriticalFail = anyCriticalFail;
        result.failedCriticalItems = failedCriticalItems;
        result.worstCategory = worstCategory;
        result.priority = priority;
        result.estimatedResolutionTime = resolutionTime;
        return result;
    }
}
