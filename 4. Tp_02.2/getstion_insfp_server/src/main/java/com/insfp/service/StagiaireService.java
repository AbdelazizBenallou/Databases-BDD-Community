package com.insfp.service;

import com.insfp.model.Stagiaire;
import com.insfp.repository.GroupeRepository;
import com.insfp.repository.StagiaireRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

public class StagiaireService {

    private static final int MAX_NOM_LENGTH = 100;
    private static final int MAX_PRENOM_LENGTH = 100;
    private static final int MAX_ADRESSE_LENGTH = 255;
    private static final int MAX_TELEPHONE_LENGTH = 20;
    private static final int MAX_EMAIL_LENGTH = 150;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final StagiaireRepository stagiaireRepository = new StagiaireRepository();
    private final GroupeRepository groupeRepository = new GroupeRepository();

    public List<Stagiaire> getAll() throws ServiceException {
        try {
            return stagiaireRepository.findAll();
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Stagiaire getById(int id) throws ServiceException {
        if (id <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Trainee ID must be positive");
        }

        try {
            return stagiaireRepository.findById(id)
                    .orElseThrow(() -> new ServiceException(
                            "STAGIAIRE_NOT_FOUND",
                            "Trainee with ID " + id + " does not exist"));
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Stagiaire create(Stagiaire stagiaire) throws ServiceException {
        validate(stagiaire);

        try {
            int id = stagiaireRepository.create(stagiaire);
            stagiaire.setId(id);
            return stagiaire;
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Stagiaire update(Stagiaire stagiaire) throws ServiceException {
        if (stagiaire == null || stagiaire.getId() <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Trainee ID must be positive");
        }

        validate(stagiaire);

        try {
            if (stagiaireRepository.findById(stagiaire.getId()).isEmpty()) {
                throw new ServiceException(
                        "STAGIAIRE_NOT_FOUND",
                        "Trainee with ID " + stagiaire.getId() + " does not exist");
            }

            if (!stagiaireRepository.update(stagiaire)) {
                throw new ServiceException(
                        "STAGIAIRE_NOT_FOUND",
                        "Trainee with ID " + stagiaire.getId() + " does not exist");
            }
            return stagiaire;
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public void delete(int id) throws ServiceException {
        if (id <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Trainee ID must be positive");
        }

        try {
            if (stagiaireRepository.findById(id).isEmpty()) {
                throw new ServiceException(
                        "STAGIAIRE_NOT_FOUND",
                        "Trainee with ID " + id + " does not exist");
            }
            if (!stagiaireRepository.deleteById(id)) {
                throw new ServiceException(
                        "STAGIAIRE_NOT_FOUND",
                        "Trainee with ID " + id + " does not exist");
            }
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    private void validate(Stagiaire stagiaire) throws ServiceException {
        if (stagiaire == null) {
            throw new ServiceException("VALIDATION_ERROR", "Trainee data is required");
        }

        stagiaire.setNom(requireText(
                stagiaire.getNom(), "Trainee last name", MAX_NOM_LENGTH));
        stagiaire.setPrenom(requireText(
                stagiaire.getPrenom(), "Trainee first name", MAX_PRENOM_LENGTH));

        validateSexe(stagiaire);
        validateBirthDate(stagiaire);
        validateDates(stagiaire);

        stagiaire.setAdresse(optionalText(
                stagiaire.getAdresse(), "Address", MAX_ADRESSE_LENGTH));
        stagiaire.setTelephone(optionalText(
                stagiaire.getTelephone(), "Phone", MAX_TELEPHONE_LENGTH));
        stagiaire.setEmail(optionalText(
                stagiaire.getEmail(), "Email", MAX_EMAIL_LENGTH));

        if (stagiaire.getEmail() != null
                && !EMAIL_PATTERN.matcher(stagiaire.getEmail()).matches()) {
            throw new ServiceException("INVALID_EMAIL", "Email format is invalid");
        }

        if (stagiaire.getGroupeId() <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Group ID must be positive");
        }

        try {
            if (groupeRepository.findById(stagiaire.getGroupeId()).isEmpty()) {
                throw new ServiceException(
                        "INVALID_GROUP",
                        "Group with ID " + stagiaire.getGroupeId() + " does not exist");
            }
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    private void validateSexe(Stagiaire stagiaire) throws ServiceException {
        if (stagiaire.getSexe() == null) {
            throw new ServiceException("INVALID_SEXE", "Gender is required");
        }

        String sexe = stagiaire.getSexe().trim();
        if ("male".equalsIgnoreCase(sexe)) {
            stagiaire.setSexe("Male");
        } else if ("female".equalsIgnoreCase(sexe)) {
            stagiaire.setSexe("Female");
        } else {
            throw new ServiceException(
                    "INVALID_SEXE", "Gender must be Male or Female");
        }
    }

    private void validateBirthDate(Stagiaire stagiaire) throws ServiceException {
        LocalDate dateNaissance = stagiaire.getDateNaissance();
        if (dateNaissance != null && dateNaissance.isAfter(LocalDate.now())) {
            throw new ServiceException(
                    "INVALID_DATE", "Birth date cannot be in the future");
        }
    }

    private void validateDates(Stagiaire stagiaire) throws ServiceException {
        if (stagiaire.getDateInscription() == null) {
            throw new ServiceException("INVALID_DATE", "Registration date is required");
        }
        if (stagiaire.getDateInscription().isAfter(LocalDate.now())) {
            throw new ServiceException(
                    "INVALID_DATE", "Registration date cannot be in the future");
        }
    }

    private String requireText(String value, String field, int maxLength)
            throws ServiceException {

        if (value == null || value.trim().isEmpty()) {
            throw new ServiceException("VALIDATION_ERROR", field + " is required");
        }

        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ServiceException(
                    "VALIDATION_ERROR",
                    field + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }

    private String optionalText(String value, String field, int maxLength)
            throws ServiceException {

        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > maxLength) {
            throw new ServiceException(
                    "VALIDATION_ERROR",
                    field + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }
}
