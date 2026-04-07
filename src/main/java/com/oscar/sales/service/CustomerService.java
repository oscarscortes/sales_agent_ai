package com.oscar.sales.service;

import com.oscar.sales.entity.Customer;
import com.oscar.sales.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public Customer findById(String id) {
        return this.customerRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Customer not found")
        );
    }

    @Transactional
    public Customer save(Customer customer) {
        return this.customerRepository.save(customer);
    }

    @Transactional
    public Customer getOrCreateCustomer(String userId) {
        return this.customerRepository.findByPhone(userId)
                .orElseGet(() -> {
                    Customer newCustomer = new Customer();
                    newCustomer.setPhone(userId);
                    newCustomer.setCreatedAt(ZonedDateTime.now(ZoneOffset.UTC));
                    return this.customerRepository.save(newCustomer);
                });
    }

    @Transactional(readOnly = true)
    public Customer findByPhone(String phone) {
        return this.customerRepository.findByPhone(phone).orElse(null);
    }

}
