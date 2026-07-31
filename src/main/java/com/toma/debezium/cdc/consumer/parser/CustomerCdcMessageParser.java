package com.toma.debezium.cdc.consumer.parser;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.toma.debezium.cdc.model.CustomerCdcEvent;
import com.toma.debezium.cdc.model.CustomerCdcPayload;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CustomerCdcMessageParser {

    private final ObjectMapper objectMapper;

    public CustomerCdcMessageParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Optional<CustomerCdcEvent> parse(String message) {
        if (message == null || message.isBlank()) {
            return Optional.empty();
        }

        try {
            DebeziumEnvelope envelope = objectMapper.readValue(message, DebeziumEnvelope.class);
            if (envelope.payload() == null) {
                return Optional.empty();
            }

            DebeziumPayload payload = envelope.payload();
            return Optional.of(new CustomerCdcEvent(payload.op(), payload.before(), payload.after()));
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("CDC 메시지 파싱에 실패했습니다.", exception);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record DebeziumEnvelope(
            DebeziumPayload payload
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record DebeziumPayload(
            String op,
            CustomerCdcPayload before,
            CustomerCdcPayload after
    ) {
    }
}