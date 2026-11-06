package com.neoguara.rooms.report.application.dtos;

import java.io.InputStream;

public record ReportDownload(InputStream content, String filename, String contentType, long sizeBytes) {
}
