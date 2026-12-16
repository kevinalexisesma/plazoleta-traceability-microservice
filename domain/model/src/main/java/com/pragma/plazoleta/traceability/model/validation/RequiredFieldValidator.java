package com.pragma.plazoleta.traceability.model.validation;

import com.pragma.plazoleta.traceability.model.exception.DomainValidationException;
import com.pragma.plazoleta.traceability.model.exception.ErrorMessage;

public final class RequiredFieldValidator {

    private RequiredFieldValidator() {
    }

    public static void validateRequired(String fieldName, Object value) {
        if (value == null) {
            throw new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format(fieldName));
        }
    }
}
