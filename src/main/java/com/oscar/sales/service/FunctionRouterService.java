package com.oscar.sales.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FunctionRouterService {

    private final QuoteService quoteService;
    private final OrderService orderService;
    private final ProductService productService;

    public FunctionRouterService(QuoteService quoteService, OrderService orderService, ProductService productService) {
        this.quoteService = quoteService;
        this.orderService = orderService;
        this.productService = productService;
    }

    public String execute(String functionName, Map<String, Object> args, String userId) {

        String normalizedFunctionName = functionName.trim().replaceAll("^/+|/+$", "");

        switch (normalizedFunctionName) {

            case "update_quote":
                return this.quoteService.updateQuote(args, userId);

            case "confirm_order":
                return this.orderService.confirmOrder(userId);

            case "product_list":
                return this.productService.findAllActiveResponse();

            case "active_quote":
                return this.quoteService.getActiveQuoteSummary(userId);

            case "create_or_update_quote":
                return this.quoteService.createOrUpdateQuote(args, userId);

            case "cancel_quote":
                return this.quoteService.cancelQuote(userId);

            case "order_status":
                return this.orderService.getOrderStatusSummary(args);

            case "orders_by_customer":
                return this.orderService.getOrdersByCustomerIdSummary(userId);

            default:
                return "No entendí la solicitud";
        }
    }

}
