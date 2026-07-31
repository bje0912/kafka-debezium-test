package com.toma.debezium.cdc.model;

public record CustomerCdcPayload(
        Long id,
        String name,
        String email,
        String status,
        String createdAt,
        String updatedAt
) {
}