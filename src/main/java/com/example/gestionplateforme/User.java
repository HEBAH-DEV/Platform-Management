package com.example.gestionplateforme;

import javafx.beans.property.*;

import java.time.LocalDate;

public class User {
    private final IntegerProperty id;
    private final StringProperty nom;
    private final StringProperty prenom;
    private final StringProperty cin;
    private final StringProperty tel;
    private final ObjectProperty<LocalDate> dateNaissance;
    private final StringProperty status;
    private final StringProperty orientation;

    public User(int id, String nom, String prenom, String cin, String tel, LocalDate dateNaissance, String status, String orientation) {
        this.id = new SimpleIntegerProperty(id);
        this.nom = new SimpleStringProperty(nom);
        this.prenom = new SimpleStringProperty(prenom);
        this.cin = new SimpleStringProperty(cin);
        this.tel = new SimpleStringProperty(tel);
        this.dateNaissance = new SimpleObjectProperty<>(dateNaissance);
        this.status = new SimpleStringProperty(status);
        this.orientation = new SimpleStringProperty(orientation);
    }

    public int getId() {
        return id.get();
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public String getNom() {
        return nom.get();
    }

    public void setNom(String nom) {
        this.nom.set(nom);
    }

    public StringProperty nomProperty() {
        return nom;
    }

    public String getPrenom() {
        return prenom.get();
    }

    public void setPrenom(String prenom) {
        this.prenom.set(prenom);
    }

    public StringProperty prenomProperty() {
        return prenom;
    }

    public String getCin() {
        return cin.get();
    }

    public void setCin(String cin) {
        this.cin.set(cin);
    }

    public StringProperty cinProperty() {
        return cin;
    }

    public String getTel() {
        return tel.get();
    }

    public void setTel(String tel) {
        this.tel.set(tel);
    }

    public StringProperty telProperty() {
        return tel;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance.get();
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance.set(dateNaissance);
    }

    public ObjectProperty<LocalDate> dateNaissanceProperty() {
        return dateNaissance;
    }

    public String getStatus() {
        return status.get();
    }

    public void setStatus(String status) {
        this.status.set(status);
    }

    public StringProperty statusProperty() {
        return status;
    }

    public String getOrientation() {
        return orientation.get();
    }

    public void setOrientation(String orientation) {
        this.orientation.set(orientation);
    }

    public StringProperty orientationProperty() {
        return orientation;
    }
}