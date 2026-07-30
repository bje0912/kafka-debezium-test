package com.toma.debezium.customer.controller.dto;

import com.toma.debezium.customer.service.dto.UpdateCustomerCommand;

public record UpdateCustomerRequest(
        String name,
        String email,
        String status
) {

    public UpdateCustomerCommand toCommand(Long id) {
        return new UpdateCustomerCommand(id, name, email, status);
    }
}