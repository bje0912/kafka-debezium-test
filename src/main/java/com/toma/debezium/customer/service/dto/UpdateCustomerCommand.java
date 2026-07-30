package com.toma.debezium.customer.service.dto;

public record UpdateCustomerCommand(
        Long id,
        String name,
        String email,
        String status
) {
}