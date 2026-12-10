package com.insfp.model;

import java.time.LocalDate;

public class Stagiaire {

    private int id;
    private String nom;
    private String prenom;
    private String sexe;
    private LocalDate dateNaissance;
    private String adresse;
    private String telephone;
    private String email;
    private LocalDate dateInscription;
    private int groupeId;

    private String groupeNom;
    private int sectionNumero;
    private String specialiteNom;
    private String specialiteCode;

    public Stagiaire() {
    }

    public Stagiaire(int id, String nom, String prenom, String sexe,
                     LocalDate dateNaissance, String adresse, String telephone,
                     String email, LocalDate dateInscription, int groupeId) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.sexe = sexe;
        this.dateNaissance = dateNaissance;
        this.adresse = adresse;
        this.telephone = telephone;
        this.email = email;
        this.dateInscription = dateInscription;
        this.groupeId = groupeId;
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

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }

    public int getGroupeId() {
        return groupeId;
    }

    public void setGroupeId(int groupeId) {
        this.groupeId = groupeId;
    }

    public String getGroupeNom() {
        return groupeNom;
    }

    public void setGroupeNom(String groupeNom) {
        this.groupeNom = groupeNom;
    }

    public int getSectionNumero() {
        return sectionNumero;
    }

    public void setSectionNumero(int sectionNumero) {
        this.sectionNumero = sectionNumero;
    }

    public String getSpecialiteNom() {
        return specialiteNom;
    }

    public void setSpecialiteNom(String specialiteNom) {
        this.specialiteNom = specialiteNom;
    }

    public String getSpecialiteCode() {
        return specialiteCode;
    }

    public void setSpecialiteCode(String specialiteCode) {
        this.specialiteCode = specialiteCode;
    }
}
