package com.neoguara.rooms.report.domain.enums;

public enum ReportType {
    EVENTS_BY_PERIOD("eventos-por-periodo");

    private final String filenamePrefix;

    ReportType(String filenamePrefix) {
        this.filenamePrefix = filenamePrefix;
    }

    public String filenamePrefix() {
        return filenamePrefix;
    }
}
