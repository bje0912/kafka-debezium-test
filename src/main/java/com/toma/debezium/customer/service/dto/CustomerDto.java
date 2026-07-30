package com.toma.debezium.customer.service.dto;

import com.toma.debezium.customer.entity.Customer;

import java.time.LocalDateTime;

public record CustomerDto(
        Long id,
        String name,
        String email,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static CustomerDto from(Customer customer) {
        return new CustomerDto(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getStatus(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
}