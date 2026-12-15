package com.example.pregatiretest2textview;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "clienti") //nume tabela din BD
public class Client implements Serializable {

    @PrimaryKey(autoGenerate = true) //id e cheie primara
    int id;
    String nume;
    String dataContract;
    String tipAbonament;
    float pret;
    boolean extraOptiuni;

    public Client(String nume, String dataContract, String tipAbonament, float pret, boolean extraOptiuni) {
        this.nume = nume;
        this.dataContract = dataContract;
        this.tipAbonament = tipAbonament;
        this.pret = pret;
        this.extraOptiuni = extraOptiuni;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getDataContract() {
        return dataContract;
    }

    public void setDataContract(String dataContract) {
        this.dataContract = dataContract;
    }

    public String getTipAbonament() {
        return tipAbonament;
    }

    public void setTipAbonament(String tipAbonament) {
        this.tipAbonament = tipAbonament;
    }

    public float getPret() {
        return pret;
    }

    public void setPret(float pret) {
        this.pret = pret;
    }

    public boolean isExtraOptiuni() {
        return extraOptiuni;
    }

    public void setExtraOptiuni(boolean extraOptiuni) {
        this.extraOptiuni = extraOptiuni;
    }

    @Override
    public String toString() {
        return "Client{" +
                "nume='" + nume + '\'' +
                ", dataContract='" + dataContract + '\'' +
                ", tipAbonament='" + tipAbonament + '\'' +
                ", pret=" + pret +
                ", extraOptiuni=" + extraOptiuni +
                '}';
    }
}
