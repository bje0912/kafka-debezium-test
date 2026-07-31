package com.toma.debezium.cdc.controller;

import com.toma.debezium.cdc.controller.dto.CdcEventResponse;
import com.toma.debezium.cdc.service.CdcEventQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cdc-events")
public class CdcEventController {

    private final CdcEventQueryService cdcEventQueryService;

    public CdcEventController(CdcEventQueryService cdcEventQueryService) {
        this.cdcEventQueryService = cdcEventQueryService;
    }

    @GetMapping
    public ResponseEntity<List<CdcEventResponse>> getRecentEvents() {
        List<CdcEventResponse> response = cdcEventQueryService.getRecentEvents().stream()
                .map(CdcEventResponse::from)
                .toList();

        return ResponseEntity.ok(response);
    }
}