package com.oscar.sales.repository;

import com.oscar.sales.entity.Quote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuoteRepository extends JpaRepository<Quote, String> {
    Quote findFirstByCustomer_IdAndStatus(String customerId, Quote.Status status);
}

