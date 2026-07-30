package com.toma.debezium.infrastructure.jpa;

import com.toma.debezium.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerJpaRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);
}