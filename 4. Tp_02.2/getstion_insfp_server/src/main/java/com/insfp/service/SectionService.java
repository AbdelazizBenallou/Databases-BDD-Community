package com.insfp.service;

import com.insfp.model.Section;
import com.insfp.repository.GroupeRepository;
import com.insfp.repository.SectionRepository;
import com.insfp.repository.SpecialiteRepository;

import java.sql.SQLException;
import java.util.List;

public class SectionService {

    private final SectionRepository sectionRepository = new SectionRepository();
    private final SpecialiteRepository specialiteRepository = new SpecialiteRepository();
    private final GroupeRepository groupeRepository = new GroupeRepository();

    public List<Section> getAll() throws ServiceException {
        try {
            return sectionRepository.findAll();
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Section getById(int id) throws ServiceException {
        if (id <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Section ID must be positive");
        }

        try {
            return sectionRepository.findById(id)
                    .orElseThrow(() -> new ServiceException(
                            "SECTION_NOT_FOUND",
                            "Section with ID " + id + " does not exist"));
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public List<Section> getBySpecialite(int specialiteId) throws ServiceException {
        if (specialiteId <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Speciality ID must be positive");
        }

        try {
            if (specialiteRepository.findById(specialiteId).isEmpty()) {
                throw new ServiceException(
                        "INVALID_SPECIALITE",
                        "Speciality with ID " + specialiteId + " does not exist");
            }
            return sectionRepository.findBySpecialiteId(specialiteId);
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Section create(Section section) throws ServiceException {
        validate(section);

        try {
            if (sectionRepository.existsByNumeroAndSpecialite(
                    section.getNumero(), section.getSpecialiteId(), 0)) {
                throw new ServiceException(
                        "DUPLICATE_SECTION",
                        "Section number already exists for this speciality");
            }

            int id = sectionRepository.create(section);
            section.setId(id);
            return section;
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public Section update(Section section) throws ServiceException {
        if (section == null || section.getId() <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Section ID must be positive");
        }

        validate(section);

        try {
            if (sectionRepository.findById(section.getId()).isEmpty()) {
                throw new ServiceException(
                        "SECTION_NOT_FOUND",
                        "Section with ID " + section.getId() + " does not exist");
            }
            if (sectionRepository.existsByNumeroAndSpecialite(
                    section.getNumero(), section.getSpecialiteId(), section.getId())) {
                throw new ServiceException(
                        "DUPLICATE_SECTION",
                        "Section number already exists for this speciality");
            }

            if (!sectionRepository.update(section)) {
                throw new ServiceException(
                        "SECTION_NOT_FOUND",
                        "Section with ID " + section.getId() + " does not exist");
            }
            return section;
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    public void delete(int id) throws ServiceException {
        if (id <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Section ID must be positive");
        }

        try {
            if (sectionRepository.findById(id).isEmpty()) {
                throw new ServiceException(
                        "SECTION_NOT_FOUND",
                        "Section with ID " + id + " does not exist");
            }
            if (groupeRepository.existsBySectionId(id)) {
                throw new ServiceException(
                        "DELETE_CONFLICT",
                        "Section cannot be deleted because it contains groups");
            }
            if (!sectionRepository.deleteById(id)) {
                throw new ServiceException(
                        "SECTION_NOT_FOUND",
                        "Section with ID " + id + " does not exist");
            }
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }

    private void validate(Section section) throws ServiceException {
        if (section == null) {
            throw new ServiceException("VALIDATION_ERROR", "Section data is required");
        }
        if (section.getNumero() <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Section number must be positive");
        }
        if (section.getSpecialiteId() <= 0) {
            throw new ServiceException("VALIDATION_ERROR", "Speciality ID must be positive");
        }

        try {
            if (specialiteRepository.findById(section.getSpecialiteId()).isEmpty()) {
                throw new ServiceException(
                        "INVALID_SPECIALITE",
                        "Speciality with ID " + section.getSpecialiteId() + " does not exist");
            }
        } catch (SQLException e) {
            throw ServiceException.databaseError(e);
        }
    }
}
