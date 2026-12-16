package com.pragma.plazoleta.traceability.model.validation;

import com.pragma.plazoleta.traceability.model.exception.DomainValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RequiredFieldValidatorTest {

    @Test
    void shouldThrowWhenValueIsMissing() {
        assertThatThrownBy(() -> RequiredFieldValidator.validateRequired("orderId", null))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("orderId is required");
    }

    @Test
    void shouldNotThrowWhenValueIsPresent() {
        assertThatCode(() -> RequiredFieldValidator.validateRequired("orderId", 7L))
                .doesNotThrowAnyException();
    }
}
