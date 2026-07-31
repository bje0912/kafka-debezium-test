package com.toma.debezium.cdc.controller.dto;

import com.toma.debezium.cdc.service.dto.CdcEventDto;

public record CdcEventResponse(
        String op,
        CdcPayloadResponse before,
        CdcPayloadResponse after
) {

    public static CdcEventResponse from(CdcEventDto event) {
        return new CdcEventResponse(
                event.op(),
                CdcPayloadResponse.from(event.before()),
                CdcPayloadResponse.from(event.after())
        );
    }
}