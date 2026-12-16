package com.pragma.plazoleta.traceability.model.exception;

public enum ErrorMessage {

    REQUIRED_FIELD("%s is required"),
    TRACE_STORAGE_UNAVAILABLE("The traceability storage is not available");

    private final String template;

    ErrorMessage(String template) {
        this.template = template;
    }

    public String format(Object... args) {
        return String.format(template, args);
    }
}
