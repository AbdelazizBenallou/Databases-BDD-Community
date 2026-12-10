package com.insfp.service;

import com.insfp.model.Specialite;
import com.insfp.repository.SectionRepository;
import com.insfp.repository.SpecialiteRepository;

import java.sql.SQLException;
import java.util.List;

public class SpecialiteService {

    private static final int MAX_NOM_LENGTH = 150;
    private static final int MAX_CODE_LENGTH = 20;

    private final SpecialiteRepository specialiteRepository = new SpecialiteRepository();
    private final SectionRepository sectionRepository = new SectionRepository();

    public List<Specialite> getAll() throws ServiceException {
        try {
            return specialiteRepository.findAll();
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Specialite getById(int id) throws ServiceException {
        if (id <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Speciality ID must be positive");
        }

        try {
            return specialiteRepository.findById(id)
                    .orElseThrow(() -> new ServiceException(
                            "SPECIALITE_NOT_FOUND",
                            "Speciality with ID " + id + " does not exist"));
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Specialite create(Specialite specialite) throws ServiceException {
        validate(specialite);

        try {
            if (specialiteRepository.existsByNom(specialite.getNom(), 0)) {
                throw new ServiceException(
                        "DUPLICATE_SPECIALITE", "Speciality name already exists");
            }
            if (specialiteRepository.existsByCode(specialite.getCode(), 0)) {
                throw new ServiceException(
                        "DUPLICATE_SPECIALITE", "Speciality code already exists");
            }

            int id = specialiteRepository.create(specialite);
            specialite.setId(id);
            return specialite;
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Specialite update(Specialite specialite) throws ServiceException {
        if (specialite == null || specialite.getId() <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Speciality ID must be positive");
        }

        validate(specialite);

        try {
            if (specialiteRepository.findById(specialite.getId()).isEmpty()) {
                throw new ServiceException(
                        "SPECIALITE_NOT_FOUND",
                        "Speciality with ID " + specialite.getId() + " does not exist");
            }
            if (specialiteRepository.existsByNom(specialite.getNom(), specialite.getId())) {
                throw new ServiceException(
                        "DUPLICATE_SPECIALITE", "Speciality name already exists");
            }
            if (specialiteRepository.existsByCode(specialite.getCode(), specialite.getId())) {
                throw new ServiceException(
                        "DUPLICATE_SPECIALITE", "Speciality code already exists");
            }

            if (!specialiteRepository.update(specialite)) {
                throw new ServiceException(
                        "SPECIALITE_NOT_FOUND",
                        "Speciality with ID " + specialite.getId() + " does not exist");
            }
            return specialite;
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public void delete(int id) throws ServiceException {
        if (id <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Speciality ID must be positive");
        }

        try {
            if (specialiteRepository.findById(id).isEmpty()) {
                throw new ServiceException(
                        "SPECIALITE_NOT_FOUND",
                        "Speciality with ID " + id + " does not exist");
            }
            if (sectionRepository.existsBySpecialiteId(id)) {
                throw new ServiceException(
                        "DELETE_CONFLICT",
                        "Speciality cannot be deleted because it contains sections");
            }
            if (!specialiteRepository.deleteById(id)) {
                throw new ServiceException(
                        "SPECIALITE_NOT_FOUND",
                        "Speciality with ID " + id + " does not exist");
            }
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    private void validate(Specialite specialite) throws ServiceException {
        if (specialite == null) {
            throw new ServiceException("VALIDATION_ERROR", "Speciality data is required");
        }

        specialite.setNom(requireText(specialite.getNom(), "Speciality name", MAX_NOM_LENGTH));
        specialite.setCode(requireText(specialite.getCode(), "Speciality code", MAX_CODE_LENGTH));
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
}
