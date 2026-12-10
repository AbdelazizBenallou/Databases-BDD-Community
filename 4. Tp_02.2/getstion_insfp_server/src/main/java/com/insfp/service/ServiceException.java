package com.insfp.service;

import java.sql.SQLException;

public class ServiceException extends Exception {

    private final String code;

    public ServiceException(String code, String message) {
        super(message);
        this.code = code;
    }

    public ServiceException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ServiceException databaseError(SQLException cause) {
        return new ServiceException("DATABASE_ERROR", "Database operation failed", cause);
    }
}
