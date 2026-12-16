package com.pragma.plazoleta.traceability.model.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExternalServiceExceptionTest {

    @Test
    void shouldKeepMessageAndOriginalCause() {
        IllegalStateException cause = new IllegalStateException("Connection refused");

        ExternalServiceException exception = new ExternalServiceException(
                ErrorMessage.TRACE_STORAGE_UNAVAILABLE.format(), cause);

        assertThat(exception)
                .isInstanceOf(DomainException.class)
                .hasMessage("The traceability storage is not available")
                .hasCause(cause);
    }
}
