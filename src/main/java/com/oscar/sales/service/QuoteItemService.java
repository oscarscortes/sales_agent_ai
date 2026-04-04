package com.oscar.sales.service;

import com.oscar.sales.entity.QuoteItem;
import com.oscar.sales.repository.QuoteItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QuoteItemService {

    private final QuoteItemRepository quoteItemRepository;

    public QuoteItemService(QuoteItemRepository quoteItemRepository) {
        this.quoteItemRepository = quoteItemRepository;
    }

    @Transactional
    public QuoteItem save(QuoteItem quoteItem) {
        return this.quoteItemRepository.save(quoteItem);
    }

    @Transactional(readOnly = true)
    public List<QuoteItem> findAllByQuote(String quoteId) {
        return this.quoteItemRepository.findAllByQuote_Id(quoteId);
    }

    @Transactional
    public void delete(QuoteItem quoteItem) {
        this.quoteItemRepository.delete(quoteItem);
    }

}
