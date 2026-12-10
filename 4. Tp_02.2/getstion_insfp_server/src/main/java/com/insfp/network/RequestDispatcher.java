package com.insfp.network;

import com.insfp.controller.GroupeController;
import com.insfp.controller.ResponseFormatter;
import com.insfp.controller.SectionController;
import com.insfp.controller.SpecialiteController;
import com.insfp.controller.StagiaireController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestDispatcher {

    private static final Logger LOGGER = Logger.getLogger(RequestDispatcher.class.getName());

    private final SpecialiteController specialiteController = new SpecialiteController();
    private final SectionController sectionController = new SectionController();
    private final GroupeController groupeController = new GroupeController();
    private final StagiaireController stagiaireController = new StagiaireController();

    public String dispatch(String requestLine) {
        if (requestLine == null || requestLine.trim().isEmpty()) {
            return ResponseFormatter.error("MALFORMED_REQUEST", "Request must not be empty");
        }

        String[] parts = split(requestLine);

        if (parts.length < 2) {
            return ResponseFormatter.error(
                    "MALFORMED_REQUEST",
                    "Request must contain an entity and an action");
        }

        String entity = parts[0].trim().toUpperCase(Locale.ROOT);
        String action = parts[1].trim().toUpperCase(Locale.ROOT);

        if (entity.isEmpty() || action.isEmpty()) {
            return ResponseFormatter.error(
                    "MALFORMED_REQUEST",
                    "Entity and action must not be empty");
        }

        String[] parameters = Arrays.copyOfRange(parts, 2, parts.length);

        try {
            return switch (entity) {
                case "SPECIALITE" -> dispatchSpecialite(action, parameters);
                case "SECTION" -> dispatchSection(action, parameters);
                case "GROUPE" -> dispatchGroupe(action, parameters);
                case "STAGIAIRE" -> dispatchStagiaire(action, parameters);
                default -> ResponseFormatter.error(
                        "UNKNOWN_ENTITY", "Unknown entity: " + entity);
            };
        } catch (NumberFormatException e) {
            return ResponseFormatter.error(
                    "INVALID_PARAMETER", "Numeric parameter is invalid");
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Unexpected error while processing request", e);
            return ResponseFormatter.error(
                    "INTERNAL_ERROR", "Unexpected server error");
        }
    }

    private String dispatchSpecialite(String action, String[] params) {
        return switch (action) {
            case "GET_ALL" -> params.length == 0
                    ? specialiteController.getAll()
                    : parameterCount("SPECIALITE", action, 0);
            case "GET_BY_ID" -> params.length == 1
                    ? specialiteController.getById(parseInt(params[0]))
                    : parameterCount("SPECIALITE", action, 1);
            case "CREATE" -> params.length == 2
                    ? specialiteController.create(params[0], params[1])
                    : parameterCount("SPECIALITE", action, 2);
            case "UPDATE" -> params.length == 3
                    ? specialiteController.update(
                            parseInt(params[0]), params[1], params[2])
                    : parameterCount("SPECIALITE", action, 3);
            case "DELETE" -> params.length == 1
                    ? specialiteController.delete(parseInt(params[0]))
                    : parameterCount("SPECIALITE", action, 1);
            default -> unknownAction("SPECIALITE", action);
        };
    }

    private String dispatchSection(String action, String[] params) {
        return switch (action) {
            case "GET_ALL" -> params.length == 0
                    ? sectionController.getAll()
                    : parameterCount("SECTION", action, 0);
            case "GET_BY_ID" -> params.length == 1
                    ? sectionController.getById(parseInt(params[0]))
                    : parameterCount("SECTION", action, 1);
            case "GET_BY_SPECIALITE" -> params.length == 1
                    ? sectionController.getBySpecialite(parseInt(params[0]))
                    : parameterCount("SECTION", action, 1);
            case "CREATE" -> params.length == 2
                    ? sectionController.create(
                            parseInt(params[0]), parseInt(params[1]))
                    : parameterCount("SECTION", action, 2);
            case "UPDATE" -> params.length == 3
                    ? sectionController.update(
                            parseInt(params[0]), parseInt(params[1]), parseInt(params[2]))
                    : parameterCount("SECTION", action, 3);
            case "DELETE" -> params.length == 1
                    ? sectionController.delete(parseInt(params[0]))
                    : parameterCount("SECTION", action, 1);
            default -> unknownAction("SECTION", action);
        };
    }

    private String dispatchGroupe(String action, String[] params) {
        return switch (action) {
            case "GET_ALL" -> params.length == 0
                    ? groupeController.getAll()
                    : parameterCount("GROUPE", action, 0);
            case "GET_BY_ID" -> params.length == 1
                    ? groupeController.getById(parseInt(params[0]))
                    : parameterCount("GROUPE", action, 1);
            case "GET_BY_SECTION" -> params.length == 1
                    ? groupeController.getBySection(parseInt(params[0]))
                    : parameterCount("GROUPE", action, 1);
            case "CREATE" -> params.length == 2
                    ? groupeController.create(params[0], parseInt(params[1]))
                    : parameterCount("GROUPE", action, 2);
            case "UPDATE" -> params.length == 3
                    ? groupeController.update(
                            parseInt(params[0]), params[1], parseInt(params[2]))
                    : parameterCount("GROUPE", action, 3);
            case "DELETE" -> params.length == 1
                    ? groupeController.delete(parseInt(params[0]))
                    : parameterCount("GROUPE", action, 1);
            default -> unknownAction("GROUPE", action);
        };
    }

    private String dispatchStagiaire(String action, String[] params) {
        return switch (action) {
            case "GET_ALL" -> params.length == 0
                    ? stagiaireController.getAll()
                    : parameterCount("STAGIAIRE", action, 0);
            case "GET_BY_ID" -> params.length == 1
                    ? stagiaireController.getById(parseInt(params[0]))
                    : parameterCount("STAGIAIRE", action, 1);
            case "CREATE" -> params.length == 8
                    ? stagiaireController.create(
                            params[0], params[1], params[2], params[3],
                            params[4], params[5], params[6], parseInt(params[7]))
                    : parameterCount("STAGIAIRE", action, 8);
            case "UPDATE" -> params.length == 9
                    ? stagiaireController.update(
                            parseInt(params[0]), params[1], params[2], params[3],
                            params[4], params[5], params[6], params[7],
                            parseInt(params[8]))
                    : parameterCount("STAGIAIRE", action, 9);
            case "DELETE" -> params.length == 1
                    ? stagiaireController.delete(parseInt(params[0]))
                    : parameterCount("STAGIAIRE", action, 1);
            default -> unknownAction("STAGIAIRE", action);
        };
    }

    private int parseInt(String value) {
        return Integer.parseInt(value.trim());
    }

    private String parameterCount(String entity, String action, int expected) {
        return ResponseFormatter.error(
                "INVALID_PARAMETER",
                entity + " " + action + " expects " + expected + " parameter(s)");
    }

    private String unknownAction(String entity, String action) {
        return ResponseFormatter.error(
                "UNKNOWN_ACTION", "Unknown action for " + entity + ": " + action);
    }

    private String[] split(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaping = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (escaping) {
                switch (c) {
                    case '|' -> current.append('|');
                    case ';' -> current.append(';');
                    case 'n' -> current.append('\n');
                    case 'r' -> current.append('\r');
                    case '\\' -> current.append('\\');
                    default -> current.append('\\').append(c);
                }
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == '|') {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (escaping) {
            current.append('\\');
        }

        tokens.add(current.toString());
        return tokens.toArray(new String[0]);
    }
}
