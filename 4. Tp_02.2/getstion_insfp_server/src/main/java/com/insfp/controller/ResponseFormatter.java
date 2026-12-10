package com.insfp.controller;

import java.util.List;

public final class ResponseFormatter {

    private static final String FIELD_SEPARATOR = "|";
    private static final String RECORD_SEPARATOR = ";";
    private static final String SUCCESS_PREFIX = "SUCCESS|";
    private static final String ERROR_PREFIX = "ERROR|";

    private ResponseFormatter() {
    }

    public static String success(String code) {
        return SUCCESS_PREFIX + code;
    }

    public static String successWithId(String code, int id) {
        return success(code) + FIELD_SEPARATOR + id;
    }

    public static String error(String code, String message) {
        return ERROR_PREFIX + code + FIELD_SEPARATOR + escape(message);
    }

    public static String single(String code, String... fields) {
        StringBuilder response = new StringBuilder(success(code));
        appendFields(response, fields);
        return response.toString();
    }

    public static String list(String code, List<String[]> records) {
        StringBuilder response = new StringBuilder(success(code))
                .append(FIELD_SEPARATOR)
                .append(records.size());

        if (!records.isEmpty()) {
            response.append(FIELD_SEPARATOR);
            for (int i = 0; i < records.size(); i++) {
                if (i > 0) {
                    response.append(RECORD_SEPARATOR);
                }
                String[] fields = records.get(i);
                for (int j = 0; j < fields.length; j++) {
                    if (j > 0) {
                        response.append(FIELD_SEPARATOR);
                    }
                    response.append(escape(fields[j]));
                }
            }
        }

        return response.toString();
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace(";", "\\;")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    private static void appendFields(StringBuilder response, String... fields) {
        for (int i = 0; i < fields.length; i++) {
            response.append(FIELD_SEPARATOR).append(escape(fields[i]));
        }
    }
}
