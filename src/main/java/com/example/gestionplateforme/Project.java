package com.example.gestionplateforme;

import javafx.beans.property.*;

public class Project {
    private final SimpleIntegerProperty idP;
    private final SimpleStringProperty intituleP;
    private final SimpleStringProperty nPorteur0;
    private final SimpleStringProperty nPorteur1;
    private final SimpleDoubleProperty montantEngage;
    private final SimpleStringProperty contNum;
    private final SimpleStringProperty contNat;

    public Project(int idP, String intituleP, String nPorteur0, String nPorteur1, double montantEngage, String contNum, String contNat) {
        this.idP = new SimpleIntegerProperty(idP);
        this.intituleP = new SimpleStringProperty(intituleP);
        this.nPorteur0 = new SimpleStringProperty(nPorteur0);
        this.nPorteur1 = new SimpleStringProperty(nPorteur1);
        this.montantEngage = new SimpleDoubleProperty(montantEngage);
        this.contNum = new SimpleStringProperty(contNum);
        this.contNat = new SimpleStringProperty(contNat);
    }

    public int getIdP() {
        return idP.get();
    }

    public String getIntituleP() {
        return intituleP.get();
    }

    public String getNPorteur0() {
        return nPorteur0.get();
    }

    public String getNPorteur1() {
        return nPorteur1.get();
    }

    public double getMontantEngage() {
        return montantEngage.get();
    }

    public String getContNum() {
        return contNum.get();
    }

    public String getContNat() {
        return contNat.get();
    }
}