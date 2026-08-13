package com.dgms.mineinspection.entity.enums;

public enum Severity {
    Low(1),
    Medium(2),
    High(3),
    Critical(5);

    private final int weight;

    Severity(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
