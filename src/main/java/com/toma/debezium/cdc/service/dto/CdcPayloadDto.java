package com.toma.debezium.cdc.service.dto;

import com.toma.debezium.cdc.model.CustomerCdcPayload;

public record CdcPayloadDto(
        Long id,
        String name,
        String email,
        String status,
        String createdAt,
        String updatedAt
) {

    public static CdcPayloadDto from(CustomerCdcPayload payload) {
        if (payload == null) {
            return null;
        }

        return new CdcPayloadDto(
                payload.id(),
                payload.name(),
                payload.email(),
                payload.status(),
                payload.createdAt(),
                payload.updatedAt()
        );
    }
}