package com.neoguara.rooms.report.application.ports;

import com.neoguara.rooms.report.domain.enums.ReportFormat;
import com.neoguara.rooms.report.domain.enums.ReportType;
import com.neoguara.rooms.report.domain.valueobjects.ReportParameters;

public interface ReportGenerator {

    boolean supports(ReportType type, ReportFormat format);

    byte[] generate(ReportParameters parameters);
}
