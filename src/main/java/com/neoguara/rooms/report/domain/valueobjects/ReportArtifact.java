package com.neoguara.rooms.report.domain.valueobjects;

import jakarta.persistence.Embeddable;

@Embeddable
public record ReportArtifact(String filename, String contentType, Long sizeBytes, String storageKey) {

    public static ReportArtifact of(String filename, String contentType, long sizeBytes, String storageKey) {
        return new ReportArtifact(filename, contentType, sizeBytes, storageKey);
    }
}
