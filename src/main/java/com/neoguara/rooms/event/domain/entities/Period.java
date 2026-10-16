package com.neoguara.rooms.event.domain.entities;

import com.neoguara.rooms.event.domain.enums.PeriodStatus;
import com.neoguara.rooms.event.domain.validation.PeriodValidation;
import com.neoguara.rooms.event.domain.valueobjects.PeriodId;
import com.neoguara.rooms.shared.domain.exceptions.InvalidStateException;
import com.neoguara.rooms.shared.domain.validation.Notification;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.EnumType;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Horário pré-definido da instituição ("Primeiro período", 08:10 às 10:20), oferecido pela
 * interface para poupar a digitação de início e fim a cada evento.
 *
 * <p>É catálogo puro: não referencia evento nem sala, não reserva horário e não passa por
 * {@code EventRequest} — escolher um período só preenche dois campos de hora na tela. Por isso
 * dois períodos podem se sobrepor: grades diferentes legitimamente cobrem o mesmo intervalo.</p>
 */
@Entity
@Table(name = "periods")
public class Period {
    @EmbeddedId
    private PeriodId id;

    private String name;
    private String description;

    /**
     * Hora do dia, não instante: o mesmo período vale para qualquer data. Guardar
     * {@code LocalDateTime} obrigaria a inventar uma data de referência.
     */
    private LocalTime startTime;
    private LocalTime endTime;

    private String color;
    @Enumerated(EnumType.STRING)
    private PeriodStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    Period () {}

    private Period(String name, String description, LocalTime startTime, LocalTime endTime, String color) {
        this.id = new PeriodId();
        this.name = name;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.color = color;
        this.status = PeriodStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public static Period create(String name, String description, LocalTime startTime, LocalTime endTime, String color) {
        Period period = new Period(name, description, startTime, endTime, color);
        Notification notification = Notification.create();
        new PeriodValidation().validate(period, notification);
        notification.raiseIfHasErrors();
        return period;
    }

    public void update(String name, String description, LocalTime startTime, LocalTime endTime, String color) {
        this.name = name;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.color = color;
        Notification notification = Notification.create();
        new PeriodValidation().validate(this, notification);
        notification.raiseIfHasErrors();
        this.updatedAt = LocalDateTime.now();
    }

    public void activate() {
        if (status == PeriodStatus.DELETED) throw new InvalidStateException("Deleted period cannot be modified");
        this.status = PeriodStatus.ACTIVE;
    }

    /**
     * Tira o período do seletor sem perdê-lo: a grade do ano passado continua consultável.
     */
    public void deactivate() {
        if (status == PeriodStatus.DELETED) throw new InvalidStateException("Deleted period cannot be modified");
        this.status = PeriodStatus.INACTIVE;
    }

    public void delete() {
        if (status != PeriodStatus.INACTIVE) throw new InvalidStateException("Period must be inactive before deletion");
        this.status = PeriodStatus.DELETED;
    }

    public PeriodId getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getColor() { return color; }
    public PeriodStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
