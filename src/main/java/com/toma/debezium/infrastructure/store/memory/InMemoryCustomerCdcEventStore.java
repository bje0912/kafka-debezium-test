package com.toma.debezium.infrastructure.store.memory;

import com.toma.debezium.cdc.model.CustomerCdcEvent;
import com.toma.debezium.infrastructure.store.CustomerCdcEventStore;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

@Component
public class InMemoryCustomerCdcEventStore implements CustomerCdcEventStore {

    private static final int MAX_RECENT_EVENTS = 100;

    private final Deque<CustomerCdcEvent> recentEvents = new ArrayDeque<>();

    @Override
    public synchronized void save(CustomerCdcEvent event) {
        recentEvents.addFirst(event);
        while (recentEvents.size() > MAX_RECENT_EVENTS) {
            recentEvents.removeLast();
        }
    }

    @Override
    public synchronized List<CustomerCdcEvent> findRecent() {
        return List.copyOf(recentEvents);
    }
}