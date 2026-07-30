package com.toma.debezium.customer.controller.dto;

import com.toma.debezium.customer.service.dto.CreateCustomerCommand;

public record CreateCustomerRequest(
        String name,
        String email,
        String status
) {

    public CreateCustomerCommand toCommand() {
        return new CreateCustomerCommand(name, email, status);
    }
}