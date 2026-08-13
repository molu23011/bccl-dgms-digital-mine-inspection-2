package com.dgms.mineinspection.entity.enums;

/**
 * Phase 6: inspection frequency, orthogonal to MineType. Existing rows created
 * before this column existed default to MONTHLY (the most complete inspection
 * type), since they were full checklists covering every module — the closest
 * semantic match among the three options.
 */
public enum InspectionType {
    DAILY("D"),
    WEEKLY("W"),
    MONTHLY("M");

    private final String code;

    InspectionType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
