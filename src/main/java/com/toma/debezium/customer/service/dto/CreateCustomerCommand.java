package com.toma.debezium.customer.service.dto;

public record CreateCustomerCommand(
        String name,
        String email,
        String status
) {
}