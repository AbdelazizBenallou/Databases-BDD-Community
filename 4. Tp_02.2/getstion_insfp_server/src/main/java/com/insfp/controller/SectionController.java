package com.insfp.controller;

import com.insfp.model.Section;
import com.insfp.service.SectionService;
import com.insfp.service.ServiceException;

import java.util.ArrayList;
import java.util.List;

public class SectionController {

    private final SectionService sectionService = new SectionService();

    public String getAll() {
        try {
            List<String[]> records = new ArrayList<>();
            for (Section section : sectionService.getAll()) {
                records.add(toFields(section));
            }
            return ResponseFormatter.list("SECTION_LIST", records);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String getById(int id) {
        try {
            return ResponseFormatter.single(
                    "SECTION_FOUND", toFields(sectionService.getById(id)));
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String getBySpecialite(int specialiteId) {
        try {
            List<String[]> records = new ArrayList<>();
            for (Section section : sectionService.getBySpecialite(specialiteId)) {
                records.add(toFields(section));
            }
            return ResponseFormatter.list("SECTION_LIST", records);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String create(int numero, int specialiteId) {
        try {
            Section section = sectionService.create(new Section(0, numero, specialiteId));
            return ResponseFormatter.successWithId("SECTION_CREATED", section.getId());
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String update(int id, int numero, int specialiteId) {
        try {
            sectionService.update(new Section(id, numero, specialiteId));
            return ResponseFormatter.successWithId("SECTION_UPDATED", id);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String delete(int id) {
        try {
            sectionService.delete(id);
            return ResponseFormatter.successWithId("SECTION_DELETED", id);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    private String[] toFields(Section section) {
        return new String[]{
                String.valueOf(section.getId()),
                String.valueOf(section.getNumero()),
                String.valueOf(section.getSpecialiteId())
        };
    }
}
