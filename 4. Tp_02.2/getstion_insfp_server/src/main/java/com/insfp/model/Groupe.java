package com.insfp.model;

public class Groupe {

    private int id;
    private String nom;
    private int sectionId;

    public Groupe() {
    }

    public Groupe(int id, String nom, int sectionId) {
        this.id = id;
        this.nom = nom;
        this.sectionId = sectionId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getSectionId() {
        return sectionId;
    }

    public void setSectionId(int sectionId) {
        this.sectionId = sectionId;
    }
}
