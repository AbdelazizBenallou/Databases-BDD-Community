package com.insfp.model;

public class Section {

    private int id;
    private int numero;
    private int specialiteId;

    public Section() {
    }

    public Section(int id, int numero, int specialiteId) {
        this.id = id;
        this.numero = numero;
        this.specialiteId = specialiteId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public int getSpecialiteId() {
        return specialiteId;
    }

    public void setSpecialiteId(int specialiteId) {
        this.specialiteId = specialiteId;
    }
}
