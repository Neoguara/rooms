package com.neoguara.rooms.report.application.ports;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface RoomReportDataPort {

    Map<UUID, String> resolveRoomLabels(Collection<UUID> roomIds);
}
