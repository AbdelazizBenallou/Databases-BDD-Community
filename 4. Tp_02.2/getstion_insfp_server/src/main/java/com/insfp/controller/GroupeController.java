package com.insfp.controller;

import com.insfp.model.Groupe;
import com.insfp.service.GroupeService;
import com.insfp.service.ServiceException;

import java.util.ArrayList;
import java.util.List;

public class GroupeController {

    private final GroupeService groupeService = new GroupeService();

    public String getAll() {
        try {
            List<String[]> records = new ArrayList<>();
            for (Groupe groupe : groupeService.getAll()) {
                records.add(toFields(groupe));
            }
            return ResponseFormatter.list("GROUPE_LIST", records);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String getById(int id) {
        try {
            return ResponseFormatter.single(
                    "GROUPE_FOUND", toFields(groupeService.getById(id)));
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String getBySection(int sectionId) {
        try {
            List<String[]> records = new ArrayList<>();
            for (Groupe groupe : groupeService.getBySection(sectionId)) {
                records.add(toFields(groupe));
            }
            return ResponseFormatter.list("GROUPE_LIST", records);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String create(String nom, int sectionId) {
        try {
            Groupe groupe = groupeService.create(new Groupe(0, nom, sectionId));
            return ResponseFormatter.successWithId("GROUPE_CREATED", groupe.getId());
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String update(int id, String nom, int sectionId) {
        try {
            groupeService.update(new Groupe(id, nom, sectionId));
            return ResponseFormatter.successWithId("GROUPE_UPDATED", id);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String delete(int id) {
        try {
            groupeService.delete(id);
            return ResponseFormatter.successWithId("GROUPE_DELETED", id);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    private String[] toFields(Groupe groupe) {
        return new String[]{
                String.valueOf(groupe.getId()),
                groupe.getNom(),
                String.valueOf(groupe.getSectionId())
        };
    }
}
