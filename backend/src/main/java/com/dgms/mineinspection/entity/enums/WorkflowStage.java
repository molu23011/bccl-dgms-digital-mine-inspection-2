package com.dgms.mineinspection.entity.enums;

public enum WorkflowStage {
    Submitted,
    Under_Review("Under Review"),
    Assigned,
    Action_Taken("Action Taken"),
    Verified,
    Closed;

    private final String label;

    WorkflowStage() {
        this.label = this.name();
    }

    WorkflowStage(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Returns the next stage in the workflow, or the same stage if already at the end.
     */
    public WorkflowStage next() {
        WorkflowStage[] values = WorkflowStage.values();
        int idx = this.ordinal();
        if (idx >= values.length - 1) {
            return this;
        }
        return values[idx + 1];
    }

    /**
     * The role permitted to advance FROM this stage.
     */
    public String requiredRole() {
        switch (this) {
            case Submitted:
            case Under_Review:
                return "Safety Officer";
            case Assigned:
                return "Mine Manager";
            case Action_Taken:
                return "DGMS Inspector";
            case Verified:
                return "General Manager";
            default:
                return null; // Closed -- no further action
        }
    }
}
