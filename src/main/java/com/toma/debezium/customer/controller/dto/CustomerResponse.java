package com.toma.debezium.customer.controller.dto;

import com.toma.debezium.customer.service.dto.CustomerDto;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static CustomerResponse from(CustomerDto customer) {
        return new CustomerResponse(
                customer.id(),
                customer.name(),
                customer.email(),
                customer.status(),
                customer.createdAt(),
                customer.updatedAt()
        );
    }
}