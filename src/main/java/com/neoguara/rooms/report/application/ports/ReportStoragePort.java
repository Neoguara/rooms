package com.neoguara.rooms.report.application.ports;

import com.neoguara.rooms.report.domain.valueobjects.ReportId;

import java.io.InputStream;

public interface ReportStoragePort {

    String store(ReportId id, String filename, byte[] content);

    InputStream load(String storageKey);

    void delete(String storageKey);
}
