package com.toma.debezium.cdc.service.dto;

import com.toma.debezium.cdc.model.CustomerCdcEvent;

public record CdcEventDto(
        String op,
        CdcPayloadDto before,
        CdcPayloadDto after
) {

    public static CdcEventDto from(CustomerCdcEvent event) {
        return new CdcEventDto(
                event.op(),
                CdcPayloadDto.from(event.before()),
                CdcPayloadDto.from(event.after())
        );
    }
}