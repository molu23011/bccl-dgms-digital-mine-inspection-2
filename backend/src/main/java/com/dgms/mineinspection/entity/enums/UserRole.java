package com.dgms.mineinspection.entity.enums;

/**
 * Final role set for Phase 5 authentication. displayName() is the exact string
 * used throughout the frontend (ROLE_CONFIG keys, sidebar data-roles attributes,
 * the role-select dropdown). "Employee" was renamed to "Mine Inspection Officer"
 * as required — this touches a handful of role-STRING references in the
 * frontend's role-based UI (disclosed in the implementation summary), but does
 * NOT change that system's logic/behavior at all.
 */
public enum UserRole {
    MINE_INSPECTION_OFFICER("Mine Inspection Officer"),
    SAFETY_OFFICER("Safety Officer"),
    MINE_MANAGER("Mine Manager"),
    DGMS_INSPECTOR("DGMS Inspector"),
    GENERAL_MANAGER("General Manager"),
    ADMIN("Admin");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static UserRole fromDisplayName(String displayName) {
        for (UserRole r : values()) {
            if (r.displayName.equalsIgnoreCase(displayName)) return r;
        }
        throw new IllegalArgumentException("Unknown role display name: " + displayName);
    }
}
