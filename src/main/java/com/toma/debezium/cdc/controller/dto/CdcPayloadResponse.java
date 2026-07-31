package com.toma.debezium.cdc.controller.dto;

import com.toma.debezium.cdc.service.dto.CdcPayloadDto;

public record CdcPayloadResponse(
        Long id,
        String name,
        String email,
        String status,
        String createdAt,
        String updatedAt
) {

    public static CdcPayloadResponse from(CdcPayloadDto payload) {
        if (payload == null) {
            return null;
        }

        return new CdcPayloadResponse(
                payload.id(),
                payload.name(),
                payload.email(),
                payload.status(),
                payload.createdAt(),
                payload.updatedAt()
        );
    }
}