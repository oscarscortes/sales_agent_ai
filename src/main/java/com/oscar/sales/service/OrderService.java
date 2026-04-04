package com.oscar.sales.service;

import com.oscar.sales.entity.*;
import com.oscar.sales.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final QuoteService quoteService;
    private final OrderItemService orderItemService;
    private final CustomerService customerService;

    public OrderService(OrderRepository orderRepository, QuoteService quoteService, OrderItemService orderItemService, CustomerService customerService) {
        this.orderRepository = orderRepository;
        this.quoteService = quoteService;
        this.orderItemService = orderItemService;
        this.customerService = customerService;
    }

    @Transactional
    public String confirmOrder(String userId) {

        Quote quote = this.quoteService.findActiveQuoteByCustomerId(userId);

        if (quote == null) {
            return "No se encontró una cotización activa para el cliente con el ID " + userId;
        }

        // Validar que la cotización no esté ya confirmada
        if (quote.isConfirmed()) {
            return "La cotización ya fue confirmada como pedido.";
        }

        // Crear el pedido
        Order order = new Order();
        order.setCustomerId(quote.getCustomerId());
        order.setTotal(quote.getTotal());
        order.setCreatedAt(ZonedDateTime.now());
        order.setQuoteId(quote.getId());
        order.setStatus(Order.Status.CREATED);

        this.orderRepository.save(order);  // guarda el pedido para generar ID

        // Copiar los items de la cotización al pedido
        for (QuoteItem quoteItem : quote.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(quoteItem.getProduct());
            orderItem.setProductId(quoteItem.getProductId());
            orderItem.setQuantity(quoteItem.getQuantity());
            orderItem.setUnitPrice(quoteItem.getUnitPrice());
            orderItem.setSubtotal(quoteItem.getSubtotal());
            orderItem.setOrderId(order.getId());
            orderItem.setColor(quoteItem.getColor());
            orderItem.setSize(quoteItem.getSize());

            this.orderItemService.save(orderItem);
        }

        // Marcar la cotización como confirmada
        quote.setConfirmed(true);
        quote.setStatus(Quote.Status.CONFIRMED);
        this.quoteService.saveQuote(quote);

        // Retornar mensaje al usuario
        return "Pedido confirmado exitosamente. Total: $" + order.getTotal() +
                ". ID de pedido: " + order.getId();
    }
}
