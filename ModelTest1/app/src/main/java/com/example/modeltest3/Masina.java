package com.example.modeltest3;

import java.io.Serializable;

public class Masina  implements Serializable {

    private String Nume;
    private float pret;
    private int lungime;
    private int latime;
    private boolean esteSport;

    public Masina(String nume, float pret, int lungime, int latime, boolean esteSport) {
        Nume = nume;
        this.pret = pret;
        this.lungime = lungime;
        this.latime = latime;
        this.esteSport = esteSport;
    }

    public String getNume() {
        return Nume;
    }

    public void setNume(String nume) {
        Nume = nume;
    }

    public float getPret() {
        return pret;
    }

    public void setPret(float pret) {
        this.pret = pret;
    }

    public int getLungime() {
        return lungime;
    }

    public void setLungime(int lungime) {
        this.lungime = lungime;
    }

    public int getLatime() {
        return latime;
    }

    public void setLatime(int latime) {
        this.latime = latime;
    }

    public boolean isEsteSport() {
        return esteSport;
    }

    public void setEsteSport(boolean esteSport) {
        this.esteSport = esteSport;
    }

    @Override
    public String toString() {
        return "Masina{" +
                "Nume='" + Nume + '\'' +
                ", pret=" + pret +
                ", lungime=" + lungime +
                ", latime=" + latime +
                ", esteSport=" + esteSport +
                '}';
    }

    public String toString2() {
        return
                "Nume='" + Nume + '\'' +
                ", pret=" + pret;
    }
}
