package com.toma.debezium.cdc.service;

import com.toma.debezium.cdc.service.dto.CdcEventDto;
import com.toma.debezium.infrastructure.store.CustomerCdcEventStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CdcEventQueryService {

    private final CustomerCdcEventStore customerCdcEventStore;

    public CdcEventQueryService(CustomerCdcEventStore customerCdcEventStore) {
        this.customerCdcEventStore = customerCdcEventStore;
    }

    public List<CdcEventDto> getRecentEvents() {
        return customerCdcEventStore.findRecent().stream()
                .map(CdcEventDto::from)
                .toList();
    }
}