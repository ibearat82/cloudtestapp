package com.gcu.cloudtestapp.model;

/**
 * Lifecycle states for a purchase order.
 */
public enum PoStatus {
    OPEN("Open"),
    RECEIVED("Received"),
    CLOSED("Closed"),
    CANCELLED("Cancelled");

    private final String label;

    PoStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
