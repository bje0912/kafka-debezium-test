package com.toma.debezium.cdc.model;

public record CustomerCdcEvent(
        String op,
        CustomerCdcPayload before,
        CustomerCdcPayload after
) {
}