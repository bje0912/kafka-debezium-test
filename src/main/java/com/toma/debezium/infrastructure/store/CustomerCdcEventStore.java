package com.toma.debezium.infrastructure.store;

import com.toma.debezium.cdc.model.CustomerCdcEvent;

import java.util.List;

public interface CustomerCdcEventStore {

    void save(CustomerCdcEvent event);

    List<CustomerCdcEvent> findRecent();
}