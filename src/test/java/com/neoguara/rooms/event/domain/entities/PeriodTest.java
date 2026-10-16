package com.neoguara.rooms.event.domain.entities;

import com.neoguara.rooms.event.domain.enums.PeriodStatus;
import com.neoguara.rooms.shared.domain.exceptions.DomainValidationException;
import com.neoguara.rooms.shared.domain.exceptions.InvalidStateException;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeriodTest {

    private Period firstPeriod() {
        return Period.create("Primeiro período", "Primeira aula do dia",
                LocalTime.of(8, 10), LocalTime.of(10, 20), "#1E88E5");
    }

    @Test
    void periodIsCreatedActive() {
        Period period = firstPeriod();
        assertEquals(PeriodStatus.ACTIVE, period.getStatus());
        assertEquals(LocalTime.of(8, 10), period.getStartTime());
        assertEquals(LocalTime.of(10, 20), period.getEndTime());
    }

    @Test
    void endTimeMustFollowStartTime() {
        DomainValidationException ex = assertThrows(DomainValidationException.class, () ->
                Period.create("Primeiro período", "Primeira aula do dia",
                        LocalTime.of(10, 20), LocalTime.of(8, 10), "#1E88E5"));
        assertTrue(ex.getNotification().getErrors().contains("endTime must be after startTime"));
    }

    @Test
    void zeroLengthPeriodIsRejected() {
        assertThrows(DomainValidationException.class, () ->
                Period.create("Instante", "Nada dura zero minuto",
                        LocalTime.of(8, 10), LocalTime.of(8, 10), "#1E88E5"));
    }

    @Test
    void colorMustBeHex() {
        DomainValidationException ex = assertThrows(DomainValidationException.class, () ->
                Period.create("Primeiro período", "Primeira aula do dia",
                        LocalTime.of(8, 10), LocalTime.of(10, 20), "azul"));
        assertTrue(ex.getNotification().getErrors().contains("color must be a hex value like #1E88E5"));
    }

    @Test
    void shorthandHexIsRejected() {
        assertThrows(DomainValidationException.class, () ->
                Period.create("Primeiro período", "Primeira aula do dia",
                        LocalTime.of(8, 10), LocalTime.of(10, 20), "#1E8"));
    }

    @Test
    void blankNameIsRejected() {
        DomainValidationException ex = assertThrows(DomainValidationException.class, () ->
                Period.create("  ", "Primeira aula do dia",
                        LocalTime.of(8, 10), LocalTime.of(10, 20), "#1E88E5"));
        assertTrue(ex.getNotification().getErrors().contains("name is required"));
    }

    @Test
    void allValidationErrorsAreReportedAtOnce() {
        DomainValidationException ex = assertThrows(DomainValidationException.class, () ->
                Period.create(null, null, LocalTime.of(10, 20), LocalTime.of(8, 10), "azul"));
        assertEquals(
                List.of("name is required", "description is required",
                        "color must be a hex value like #1E88E5", "endTime must be after startTime"),
                ex.getNotification().getErrors());
    }

    @Test
    void overlappingPeriodsAreAllowed() {
        // O período é rótulo de horário, não reserva: grades diferentes cobrem o mesmo intervalo.
        assertDoesNotThrow(() -> Period.create("Manhã A", "Grade integral",
                LocalTime.of(8, 10), LocalTime.of(10, 20), "#1E88E5"));
        assertDoesNotThrow(() -> Period.create("Manhã B", "Grade técnica",
                LocalTime.of(9, 0), LocalTime.of(11, 0), "#43A047"));
    }

    @Test
    void periodCannotBeDeletedWhileActive() {
        Period period = firstPeriod();
        InvalidStateException ex = assertThrows(InvalidStateException.class, period::delete);
        assertEquals("Period must be inactive before deletion", ex.getMessage());
        assertEquals(PeriodStatus.ACTIVE, period.getStatus());
    }

    @Test
    void periodIsDeletedOnceInactive() {
        Period period = firstPeriod();
        period.deactivate();
        period.delete();
        assertEquals(PeriodStatus.DELETED, period.getStatus());
    }

    @Test
    void deletedPeriodCannotBeReactivatedOrDeletedAgain() {
        Period period = firstPeriod();
        period.deactivate();
        period.delete();
        assertThrows(InvalidStateException.class, period::activate);
        assertThrows(InvalidStateException.class, period::delete);
        assertEquals(PeriodStatus.DELETED, period.getStatus());
    }

    @Test
    void updateReplacesScheduleAndKeepsStatus()  {
        Period period = firstPeriod();
        period.deactivate();
        period.update("Segundo período", "Segunda aula do dia",
                LocalTime.of(10, 30), LocalTime.of(12, 40), "#43A047");
        assertEquals("Segundo período", period.getName());
        assertEquals(LocalTime.of(10, 30), period.getStartTime());
        assertEquals(PeriodStatus.INACTIVE, period.getStatus());
    }

    @Test
    void updateRejectsInvertedSchedule() {
        Period period = firstPeriod();
        assertThrows(DomainValidationException.class, () ->
                period.update("Primeiro período", "Primeira aula do dia",
                        LocalTime.of(10, 20), LocalTime.of(8, 10), "#1E88E5"));
    }
}
