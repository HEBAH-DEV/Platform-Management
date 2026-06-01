package com.example.gestionplateforme;

import javafx.beans.property.*;

import java.time.LocalDate;

public class Reservation {
    private final SimpleIntegerProperty idReservation;
    private final SimpleStringProperty salle;
    private final SimpleObjectProperty<LocalDate> date;
    private final SimpleStringProperty timeSlot;
    private final SimpleStringProperty cin;

    public Reservation(int idReservation, String salle, LocalDate date, String timeSlot, String cin) {
        this.idReservation = new SimpleIntegerProperty(idReservation);
        this.salle = new SimpleStringProperty(salle);
        this.date = new SimpleObjectProperty<>(date);
        this.timeSlot = new SimpleStringProperty(timeSlot);
        this.cin = new SimpleStringProperty(cin);
    }

    public int getIdReservation() {
        return idReservation.get();
    }

    public SimpleIntegerProperty idReservationProperty() {
        return idReservation;
    }

    public void setIdReservation(int idReservation) {
        this.idReservation.set(idReservation);
    }

    public String getSalle() {
        return salle.get();
    }

    public SimpleStringProperty salleProperty() {
        return salle;
    }

    public void setSalle(String salle) {
        this.salle.set(salle);
    }

    public LocalDate getDate() {
        return date.get();
    }

    public SimpleObjectProperty<LocalDate> dateProperty() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date.set(date);
    }

    public String getTimeSlot() {
        return timeSlot.get();
    }

    public SimpleStringProperty timeSlotProperty() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot.set(timeSlot);
    }

    public String getCin() {
        return cin.get();
    }

    public SimpleStringProperty cinProperty() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin.set(cin);
    }
}