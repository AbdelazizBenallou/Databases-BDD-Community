package com.insfp.service;

import com.insfp.model.Groupe;
import com.insfp.repository.GroupeRepository;
import com.insfp.repository.SectionRepository;
import com.insfp.repository.StagiaireRepository;

import java.sql.SQLException;
import java.util.List;

public class GroupeService {

    private static final int MAX_NOM_LENGTH = 100;

    private final GroupeRepository groupeRepository = new GroupeRepository();
    private final SectionRepository sectionRepository = new SectionRepository();
    private final StagiaireRepository stagiaireRepository = new StagiaireRepository();

    public List<Groupe> getAll() throws ServiceException {
        try {
            return groupeRepository.findAll();
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Groupe getById(int id) throws ServiceException {
        if (id <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Group ID must be positive");
        }

        try {
            return groupeRepository.findById(id)
                    .orElseThrow(() -> new ServiceException(
                            "GROUPE_NOT_FOUND",
                            "Group with ID " + id + " does not exist"));
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public List<Groupe> getBySection(int sectionId) throws ServiceException {
        if (sectionId <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Section ID must be positive");
        }

        try {
            if (sectionRepository.findById(sectionId).isEmpty()) {
                throw new ServiceException(
                        "INVALID_SECTION",
                        "Section with ID " + sectionId + " does not exist");
            }
            return groupeRepository.findBySectionId(sectionId);
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Groupe create(Groupe groupe) throws ServiceException {
        validate(groupe);

        try {
            if (groupeRepository.existsByNomAndSection(
                    groupe.getNom(), groupe.getSectionId(), 0)) {
                throw new ServiceException(
                        "DUPLICATE_GROUPE",
                        "Group name already exists for this section");
            }

            int id = groupeRepository.create(groupe);
            groupe.setId(id);
            return groupe;
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Groupe update(Groupe groupe) throws ServiceException {
        if (groupe == null || groupe.getId() <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Group ID must be positive");
        }

        validate(groupe);

        try {
            if (groupeRepository.findById(groupe.getId()).isEmpty()) {
                throw new ServiceException(
                        "GROUPE_NOT_FOUND",
                        "Group with ID " + groupe.getId() + " does not exist");
            }
            if (groupeRepository.existsByNomAndSection(
                    groupe.getNom(), groupe.getSectionId(), groupe.getId())) {
                throw new ServiceException(
                        "DUPLICATE_GROUPE",
                        "Group name already exists for this section");
            }

            if (!groupeRepository.update(groupe)) {
                throw new ServiceException(
                        "GROUPE_NOT_FOUND",
                        "Group with ID " + groupe.getId() + " does not exist");
            }
            return groupe;
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public void delete(int id) throws ServiceException {
        if (id <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Group ID must be positive");
        }

        try {
            if (groupeRepository.findById(id).isEmpty()) {
                throw new ServiceException(
                        "GROUPE_NOT_FOUND",
                        "Group with ID " + id + " does not exist");
            }
            if (stagiaireRepository.existsByGroupeId(id)) {
                throw new ServiceException(
                        "DELETE_CONFLICT",
                        "Group cannot be deleted because it contains trainees");
            }
            if (!groupeRepository.deleteById(id)) {
                throw new ServiceException(
                        "GROUPE_NOT_FOUND",
                        "Group with ID " + id + " does not exist");
            }
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    private void validate(Groupe groupe) throws ServiceException {
        if (groupe == null) {
            throw new ServiceException("VALIDATION_ERROR", "Group data is required");
        }

        if (groupe.getNom() == null || groupe.getNom().trim().isEmpty()) {
            throw new ServiceException("VALIDATION_ERROR", "Group name is required");
        }

        String nom = groupe.getNom().trim();
        if (nom.length() > MAX_NOM_LENGTH) {
            throw new ServiceException(
                    "VALIDATION_ERROR",
                    "Group name must not exceed " + MAX_NOM_LENGTH + " characters");
        }
        groupe.setNom(nom);

        if (groupe.getSectionId() <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Section ID must be positive");
        }

        try {
            if (sectionRepository.findById(groupe.getSectionId()).isEmpty()) {
                throw new ServiceException(
                        "INVALID_SECTION",
                        "Section with ID " + groupe.getSectionId() + " does not exist");
            }
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }
}
