package com.pragma.plazoleta.traceability.model.ordertrace;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @Test
    void shouldKnowEveryStatusThatTheFoodCourtSends() {
        assertThat(OrderStatus.values())
                .extracting(Enum::name)
                .containsExactly("PENDING", "IN_PREPARATION", "READY", "DELIVERED", "CANCELLED");
    }
}
