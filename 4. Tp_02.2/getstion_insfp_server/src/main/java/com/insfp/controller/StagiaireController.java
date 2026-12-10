package com.insfp.controller;

import com.insfp.model.Stagiaire;
import com.insfp.service.ServiceException;
import com.insfp.service.StagiaireService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class StagiaireController {

    private final StagiaireService stagiaireService = new StagiaireService();

    public String getAll() {
        try {
            List<String[]> records = new ArrayList<>();
            for (Stagiaire stagiaire : stagiaireService.getAll()) {
                records.add(toFields(stagiaire));
            }
            return ResponseFormatter.list("STAGIAIRE_LIST", records);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String getById(int id) {
        try {
            return ResponseFormatter.single(
                    "STAGIAIRE_FOUND", toFields(stagiaireService.getById(id)));
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String create(String nom, String prenom, String sexe, String dateNaissance,
                         String adresse, String telephone, String email, int groupeId) {
        LocalDate birthDate;
        try {
            birthDate = parseDate(dateNaissance);
        } catch (DateTimeParseException e) {
            return ResponseFormatter.error(
                    "INVALID_DATE", "Birth date must use the yyyy-MM-dd format");
        }

        try {
            Stagiaire stagiaire = new Stagiaire(
                    0, nom, prenom, sexe, birthDate, adresse, telephone, email,
                    LocalDate.now(), groupeId);

            Stagiaire created = stagiaireService.create(stagiaire);
            return ResponseFormatter.successWithId("STAGIAIRE_CREATED", created.getId());
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String update(int id, String nom, String prenom, String sexe, String dateNaissance,
                         String adresse, String telephone, String email, int groupeId) {
        LocalDate birthDate;
        try {
            birthDate = parseDate(dateNaissance);
        } catch (DateTimeParseException e) {
            return ResponseFormatter.error(
                    "INVALID_DATE", "Birth date must use the yyyy-MM-dd format");
        }

        try {
            Stagiaire stagiaire = stagiaireService.getById(id);
            stagiaire.setNom(nom);
            stagiaire.setPrenom(prenom);
            stagiaire.setSexe(sexe);
            stagiaire.setDateNaissance(birthDate);
            stagiaire.setAdresse(adresse);
            stagiaire.setTelephone(telephone);
            stagiaire.setEmail(email);
            stagiaire.setGroupeId(groupeId);

            stagiaireService.update(stagiaire);
            return ResponseFormatter.successWithId("STAGIAIRE_UPDATED", id);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String delete(int id) {
        try {
            stagiaireService.delete(id);
            return ResponseFormatter.successWithId("STAGIAIRE_DELETED", id);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(value.trim());
    }

    private String[] toFields(Stagiaire stagiaire) {
        return new String[]{
                String.valueOf(stagiaire.getId()),
                stagiaire.getNom(),
                stagiaire.getPrenom(),
                stagiaire.getSexe(),
                toText(stagiaire.getDateNaissance()),
                stagiaire.getAdresse(),
                stagiaire.getTelephone(),
                stagiaire.getEmail(),
                toText(stagiaire.getDateInscription()),
                String.valueOf(stagiaire.getGroupeId()),
                stagiaire.getGroupeNom(),
                String.valueOf(stagiaire.getSectionNumero()),
                stagiaire.getSpecialiteNom(),
                stagiaire.getSpecialiteCode()
        };
    }

    private String toText(LocalDate date) {
        return date == null ? null : date.toString();
    }
}
