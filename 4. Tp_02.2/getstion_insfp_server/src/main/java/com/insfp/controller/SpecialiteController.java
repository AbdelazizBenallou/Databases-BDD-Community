package com.insfp.controller;

import com.insfp.model.Specialite;
import com.insfp.service.ServiceException;
import com.insfp.service.SpecialiteService;

import java.util.ArrayList;
import java.util.List;

public class SpecialiteController {

    private final SpecialiteService specialiteService = new SpecialiteService();

    public String getAll() {
        try {
            List<String[]> records = new ArrayList<>();
            for (Specialite specialite : specialiteService.getAll()) {
                records.add(toFields(specialite));
            }
            return ResponseFormatter.list("SPECIALITE_LIST", records);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String getById(int id) {
        try {
            return ResponseFormatter.single(
                    "SPECIALITE_FOUND", toFields(specialiteService.getById(id)));
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String create(String nom, String code) {
        try {
            Specialite specialite = specialiteService.create(new Specialite(0, nom, code));
            return ResponseFormatter.successWithId("SPECIALITE_CREATED", specialite.getId());
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String update(int id, String nom, String code) {
        try {
            specialiteService.update(new Specialite(id, nom, code));
            return ResponseFormatter.successWithId("SPECIALITE_UPDATED", id);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    public String delete(int id) {
        try {
            specialiteService.delete(id);
            return ResponseFormatter.successWithId("SPECIALITE_DELETED", id);
        } catch (ServiceException e) {
            return ResponseFormatter.error(e.getCode(), e.getMessage());
        }
    }

    private String[] toFields(Specialite specialite) {
        return new String[]{
                String.valueOf(specialite.getId()),
                specialite.getNom(),
                specialite.getCode()
        };
    }
}
