package com.oscar.sales.service;

import com.oscar.sales.entity.Product;
import com.oscar.sales.entity.Quote;
import com.oscar.sales.entity.QuoteItem;
import com.oscar.sales.repository.QuoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final ProductService productService;
    private final CustomerService customerService;
    private final QuoteItemService quoteItemService;

    ObjectMapper objectMapper = new ObjectMapper();

    Logger logger = LoggerFactory.getLogger(QuoteService.class);

    public QuoteService(QuoteRepository quoteRepository, ProductService productService, CustomerService customerService, QuoteItemService quoteItemService) {
        this.quoteRepository = quoteRepository;
        this.productService = productService;
        this.customerService = customerService;
        this.quoteItemService = quoteItemService;
    }

    @Transactional
    public String createQuote(Map<String, Object> args, String userId) {

        String productName = (String) args.get("product");
        Integer quantity = (Integer) args.get("quantity");

        Quote quote = this.findActiveQuoteByCustomerId(userId);

        if (quote == null) {
            logger.info("No active quote found for customer {}, creating new one", userId);
            quote = new Quote();
            quote.setCustomerId(userId);
            quote.setCreatedAt(ZonedDateTime.now(ZoneOffset.UTC));
            quote.setStatus(Quote.Status.ACTIVE);
            quote = this.quoteRepository.save(quote);
        }

        Product product = this.productService.findByNameLike(productName);

        if (product == null) {
            return "No encontré el producto " + productName;
        }

        QuoteItem item = new QuoteItem();
        item.setProduct(product);
        item.setProductId(product.getId());
        item.setQuantity(quantity);
        item.setUnitPrice(product.getBasePrice());
        item.setSubtotal(product.getBasePrice() * quantity);
        item.setQuoteId(quote.getId());
        item.setCreatedAt(ZonedDateTime.now(ZoneOffset.UTC));
        this.quoteItemService.save(item);

        logger.info("Added item to quote {}: {} x {}", quote.getId(), quantity, productName);

        List<QuoteItem> items = this.quoteItemService.findAllByQuote(quote.getId());
        if (items.isEmpty()) {
            return "No pude agregar el producto a la cotización. Intenta de nuevo.";
        }
        logger.info("Total items in quote {}: {}", quote.getId(), items.size());

        double total = items.stream().mapToDouble(QuoteItem::getSubtotal).sum();

        quote.setTotal(total);

        logger.info("Updated quote {}: {} x {}, {}", quote.getId(), total, productName, quote.getStatus());
        this.quoteRepository.save(quote);

        return "He creado una cotización de " +
                items.stream()
                        .map(i -> i.getProduct().getName() + " ($" + i.getUnitPrice() + ")")
                        .reduce((a, b) -> a + ", " + b).orElse("") +
                " por $" + quote.getTotal() + ". ¿Deseas agregar más productos o confirmar?";
    }

    @Transactional
    public String updateQuote(Map<String, Object> args, String userId) {

        String quoteId = (String) args.get("quote_id");
        Quote quote = this.quoteRepository.findById(quoteId).orElseThrow(
                () -> new RuntimeException("Quote not found")
        );

        if (!quote.getCustomerId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        String productName = (String) args.get("product");
        Integer quantity = (Integer) args.get("quantity");

        Product product = this.productService.findByNameLike(productName);

        QuoteItem item = new QuoteItem();
        item.setProduct(product);
        item.setProductId(product.getId());
        item.setQuantity(quantity);
        item.setUnitPrice(product.getBasePrice());
        item.setSubtotal(product.getBasePrice() * quantity);
        item.setQuoteId(quote.getId());
        item.setCreatedAt(ZonedDateTime.now(ZoneOffset.UTC));
        this.quoteItemService.save(item);

        List<QuoteItem> items = this.quoteItemService.findAllByQuote(quote.getId());
        double total = items.stream().mapToDouble(QuoteItem::getSubtotal).sum();

        quote.setTotal(total);

        this.quoteRepository.save(quote);

        return "Actualicé tu cotización a " + quantity + " " + productName +
                " por $" + quote.getTotal() + ". ¿Deseas confirmar?";
    }

    @Transactional
    public String createOrUpdateQuote(Map<String, Object> args, String userId) {
        List<Map<String, Object>> items = (List<Map<String, Object>>) args.get("items");

        Quote quote = this.findActiveQuoteByCustomerId(userId);

        if (quote == null) {
            quote = new Quote();
            quote.setCustomerId(userId);
            quote.setStatus(Quote.Status.ACTIVE);
            quote.setCreatedAt(ZonedDateTime.now(ZoneOffset.UTC));
            this.quoteRepository.save(quote);
        } else {
            quote.setModifiedAt(ZonedDateTime.now(ZoneOffset.UTC));
        }

        for (Map<String, Object> itemData : items) {

            String productName = (String) itemData.get("product");
            Integer quantity = (Integer) itemData.get("quantity");
            String color = (String) itemData.getOrDefault("color", null);
            String size = (String) itemData.getOrDefault("size", null);
            String operation = (String) itemData.getOrDefault("operation", "add");

            Product product = this.productService.findByNameLike(productName);

            if (product == null) {
                return "No encontré el producto " + productName;
            }

            List<QuoteItem> matchingItems = quote.getItems().stream()
                    .filter(i -> i.getProduct().getId().equals(product.getId()))
                    .collect(Collectors.toList());

            switch (operation) {

                case "add":
                    handleAdd(quote, product, quantity, color, size);
                    break;

                case "edit":
                    handleUpdate(matchingItems, quantity, color, size);
                    break;

                case "remove":
                    handleRemove(quote, matchingItems);
                    break;
            }

        }

        recalculateTotal(quote);

        this.quoteRepository.save(quote);

        return buildQuoteResponse(quote);
    }

    private void handleAdd(Quote quote, Product product, Integer quantity, String color, String size) {

        Optional<QuoteItem> existing = quote.getItems().stream()
                .filter(i ->
                        i.getProduct().getId().equals(product.getId()) &&
                                Objects.equals(i.getColor(), color) &&
                                Objects.equals(i.getSize(), size)
                )
                .findFirst();

        if (existing.isPresent()) {
            QuoteItem qi = existing.get();
            qi.setQuantity(qi.getQuantity() + quantity);
            qi.setSubtotal(qi.getQuantity() * qi.getUnitPrice());
            qi.setModifiedAt(ZonedDateTime.now(ZoneOffset.UTC));
            this.quoteItemService.save(qi);
        } else {
            QuoteItem qi = new QuoteItem();
            qi.setQuote(quote);
            qi.setQuoteId(quote.getId());
            qi.setProduct(product);
            qi.setProductId(product.getId());
            qi.setQuantity(quantity);
            qi.setColor(color);
            qi.setSize(size);
            qi.setUnitPrice(product.getBasePrice());
            qi.setSubtotal(quantity * product.getBasePrice());
            qi.setCreatedAt(ZonedDateTime.now(ZoneOffset.UTC));

            this.quoteItemService.save(qi);
            quote.getItems().add(qi);
        }
    }

    private void handleUpdate(List<QuoteItem> matchingItems, Integer quantity, String color, String size) {
        if (matchingItems.isEmpty()) {
            return;
        }
        for (QuoteItem qi : matchingItems) {

            if (quantity != null && quantity > 0) {
                qi.setQuantity(quantity);
            }

            if (color != null) {
                qi.setColor(color);
            }

            if (size != null) {
                qi.setSize(size);
            }

            qi.setSubtotal(qi.getQuantity() * qi.getUnitPrice());
            qi.setModifiedAt(ZonedDateTime.now(ZoneOffset.UTC));
            this.quoteItemService.save(qi);
        }
    }

    private void handleRemove(Quote quote, List<QuoteItem> matchingItems) {
        if (matchingItems.isEmpty()) {
            return;
        }
        for (QuoteItem qi : matchingItems) {
            this.quoteItemService.delete(qi);
            quote.getItems().remove(qi);
        }
    }

    private void recalculateTotal(Quote quote) {
        double total = quote.getItems().stream()
                .mapToDouble(QuoteItem::getSubtotal)
                .sum();

        quote.setTotal(total);
    }

    private String buildQuoteResponse(Quote quote) {

        String items = quote.getItems().stream()
                .map(i -> i.getQuantity() + "x " + (i.getProduct() != null ? i.getProduct().getName() : ""))
                .collect(Collectors.joining("\n"));

        return "🧾 Tu cotización:\n" +
                items +
                "\nTotal: $" + quote.getTotal() +
                "\n\n¿Deseas confirmar?";
    }

    @Transactional(readOnly = true)
    public Optional<Quote> findQuoteById(String quoteId) {
        return this.quoteRepository.findById(quoteId);
    }

    @Transactional
    public Quote saveQuote(Quote quote) {
        return this.quoteRepository.save(quote);
    }

    @Transactional(readOnly = true)
    public Quote findActiveQuoteByCustomerId(String customerId) {
        return this.quoteRepository.findFirstByCustomer_IdAndStatus(customerId, Quote.Status.ACTIVE);
    }

    @Transactional(readOnly = true)
    public String getActiveQuoteSummary(String userId) {

        Quote quote = this.findActiveQuoteByCustomerId(userId);

        if (quote == null) {
            return "No tienes cotización activa.";
        }

        String items = quote.getItems().stream()
                .map(i -> i.getQuantity() + "x " + i.getProduct().getName())
                .collect(Collectors.joining("\n"));

        logger.info(objectMapper.writeValueAsString(quote));
        return objectMapper.writeValueAsString(quote);
    }

    @Transactional
    public String cancelQuote(String userId) {
        Quote quote = this.findActiveQuoteByCustomerId(userId);
        if (quote == null) {
            return "No tienes cotización activa para cancelar.";
        }
        quote.setStatus(Quote.Status.CANCELLED);
        quote.setModifiedAt(ZonedDateTime.now(ZoneOffset.UTC));
        this.quoteRepository.save(quote);
        return "He cancelado tu cotización.";
    }
}
