package com.toma.debezium.customer.service;

import com.toma.debezium.common.exception.BusinessException;
import com.toma.debezium.customer.entity.Customer;
import com.toma.debezium.customer.service.dto.CreateCustomerCommand;
import com.toma.debezium.customer.service.dto.CustomerDto;
import com.toma.debezium.customer.service.dto.DeleteCustomerCommand;
import com.toma.debezium.customer.service.dto.UpdateCustomerCommand;
import com.toma.debezium.infrastructure.jpa.CustomerJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {

    private final CustomerJpaRepository customerJpaRepository;

    public CustomerService(CustomerJpaRepository customerJpaRepository) {
        this.customerJpaRepository = customerJpaRepository;
    }

    public CustomerDto createCustomer(CreateCustomerCommand command) {
        validateRequired(command.name(), command.email());
        validateDuplicatedEmail(command.email());

        Customer customer = Customer.builder()
                .name(command.name())
                .email(command.email())
                .status(command.status())
                .build();

        return CustomerDto.from(customerJpaRepository.save(customer));
    }

    public CustomerDto updateCustomer(UpdateCustomerCommand command) {
        validateRequired(command.name(), command.email());

        Customer customer = getCustomerEntity(command.id());
        validateDuplicatedEmailWhenChanged(customer, command.email());

        customer.update(command.name(), command.email(), command.status());
        return CustomerDto.from(customer);
    }

    public void deleteCustomer(DeleteCustomerCommand command) {
        Customer customer = getCustomerEntity(command.id());
        customerJpaRepository.delete(customer);
    }

    @Transactional(readOnly = true)
    public CustomerDto getCustomer(Long id) {
        return CustomerDto.from(getCustomerEntity(id));
    }

    private Customer getCustomerEntity(Long id) {
        return customerJpaRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("고객을 찾을 수 없습니다. id=" + id));
    }

    private void validateRequired(String name, String email) {
        if (name == null || name.isBlank()) {
            throw BusinessException.badRequest("고객 이름은 필수입니다.");
        }
        if (email == null || email.isBlank()) {
            throw BusinessException.badRequest("고객 이메일은 필수입니다.");
        }
    }

    private void validateDuplicatedEmail(String email) {
        if (customerJpaRepository.existsByEmail(email)) {
            throw BusinessException.badRequest("이미 사용 중인 고객 이메일입니다. email=" + email);
        }
    }

    private void validateDuplicatedEmailWhenChanged(Customer customer, String email) {
        if (!customer.getEmail().equals(email)) {
            validateDuplicatedEmail(email);
        }
    }
}