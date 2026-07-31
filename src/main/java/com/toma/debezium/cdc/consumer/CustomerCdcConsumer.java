package com.toma.debezium.cdc.consumer;

import com.toma.debezium.cdc.model.CustomerCdcEvent;
import com.toma.debezium.cdc.consumer.parser.CustomerCdcMessageParser;
import com.toma.debezium.infrastructure.store.CustomerCdcEventStore;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CustomerCdcConsumer {

    private static final Logger log = LoggerFactory.getLogger(CustomerCdcConsumer.class);

    private final CustomerCdcMessageParser customerCdcMessageParser;
    private final CustomerCdcEventStore customerCdcEventStore;

    public CustomerCdcConsumer(
            CustomerCdcMessageParser customerCdcMessageParser,
            CustomerCdcEventStore customerCdcEventStore
    ) {
        this.customerCdcMessageParser = customerCdcMessageParser;
        this.customerCdcEventStore = customerCdcEventStore;
    }

    @KafkaListener(topics = "${app.kafka.customer-cdc.topic}")
    public void consume(ConsumerRecord<String, String> record) {
        Optional<CustomerCdcEvent> parsedEvent = customerCdcMessageParser.parse(record.value());
        if (parsedEvent.isEmpty()) {
            log.info(
                    "customers CDC tombstone 메시지를 수신했습니다. topic={}, partition={}, offset={}",
                    record.topic(),
                    record.partition(),
                    record.offset()
            );
            return;
        }

        CustomerCdcEvent event = parsedEvent.get();
        // TODO 스터디 목적으로 kafka Message를 읽어와서 in-memory 저장, 추후 다른 저장소로 교체 가능 ex) Redis, Elasticsearch, etc.
        customerCdcEventStore.save(event);

        log.info(
                "customers CDC 메시지를 저장했습니다. topic={}, partition={}, offset={}, op={}, beforeExists={}, afterExists={}, storedCount={}",
                record.topic(),
                record.partition(),
                record.offset(),
                event.op(),
                event.before() != null,
                event.after() != null,
                customerCdcEventStore.findRecent().size()
        );
    }
}