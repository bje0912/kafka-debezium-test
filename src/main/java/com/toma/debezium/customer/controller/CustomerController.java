package com.toma.debezium.customer.controller;

import com.toma.debezium.customer.controller.dto.CreateCustomerRequest;
import com.toma.debezium.customer.controller.dto.CustomerResponse;
import com.toma.debezium.customer.controller.dto.UpdateCustomerRequest;
import com.toma.debezium.customer.service.CustomerService;
import com.toma.debezium.customer.service.dto.CustomerDto;
import com.toma.debezium.customer.service.dto.DeleteCustomerCommand;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CreateCustomerRequest request) {
        CustomerDto customer = customerService.createCustomer(request.toCommand());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(customer.id())
                .toUri();

        return ResponseEntity.created(location)
                .body(CustomerResponse.from(customer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @RequestBody UpdateCustomerRequest request
    ) {
        CustomerDto customer = customerService.updateCustomer(request.toCommand(id));
        return ResponseEntity.ok(CustomerResponse.from(customer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(new DeleteCustomerCommand(id));
        return ResponseEntity.noContent().build();
    }
}