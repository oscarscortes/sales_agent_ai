package com.oscar.sales.repository;

import com.oscar.sales.entity.QuoteItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuoteItemRepository extends JpaRepository<QuoteItem, String> {
    List<QuoteItem> findAllByQuote_Id(String quoteId);
}

