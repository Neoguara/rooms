package com.neoguara.rooms.event.domain.services;

import com.neoguara.rooms.event.domain.entities.EventChangeItem;
import com.neoguara.rooms.event.domain.valueobjects.EventSnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class EventRequestConflicts {

    private EventRequestConflicts() {}

    public static List<OccupiedSlot> claims(List<EventChangeItem> items) {
        return items.stream()
                .map(EventRequestConflicts::claimedBy)
                .filter(Objects::nonNull)
                .toList();
    }

    public static List<EventConflict> preview(List<EventChangeItem> items, RoomOccupancy occupancy) {
        List<EventConflict> conflicts = new ArrayList<>();
        Set<UUID> released = new HashSet<>();
        List<OccupiedSlot> claimed = new ArrayList<>();

        for (EventChangeItem item : items) {
            releasedBy(item).ifPresent(released::add);

            OccupiedSlot slot = claimedBy(item);
            if (slot == null) continue;

            conflicts.addAll(EventConflict.against(slot, occupantsAround(slot, occupancy, released, claimed)));
            claimed.add(slot);
        }
        return conflicts;
    }

    private static List<OccupiedSlot> occupantsAround(
            OccupiedSlot slot,
            RoomOccupancy occupancy,
            Set<UUID> released,
            List<OccupiedSlot> claimed
    ) {
        List<OccupiedSlot> occupants = new ArrayList<>(
                occupancy.occupying(slot.roomId(), slot.startAt(), slot.endAt()).stream()
                        .filter(event -> event.getStatus().occupiesRoom())
                        .map(OccupiedSlot::of)
                        .filter(occupant -> !released.contains(occupant.id()))
                        .toList());
        occupants.addAll(claimed);
        return occupants;
    }

    private static Optional<UUID> releasedBy(EventChangeItem item) {
        return switch (item.getType()) {
            case CANCEL, DISCARD, UPDATE -> Optional.of(item.getEventId().id());
            case CREATE, REACTIVATE -> Optional.empty();
        };
    }

    private static OccupiedSlot claimedBy(EventChangeItem item) {
        return switch (item.getType()) {
            case CREATE -> slot(identityOf(item), item.getAfter());
            case UPDATE -> slot(item.getEventId().id(), item.getAfter());
            case REACTIVATE -> slot(item.getEventId().id(), item.getBefore());
            case CANCEL, DISCARD -> null;
        };
    }

    private static UUID identityOf(EventChangeItem item) {
        return item.getEventId() != null ? item.getEventId().id() : item.getId().id();
    }

    private static OccupiedSlot slot(UUID id, EventSnapshot snapshot) {
        return new OccupiedSlot(
                id, snapshot.getRoomId(), snapshot.getTitle(),
                snapshot.getStartAt(), snapshot.getEndAt());
    }
}
