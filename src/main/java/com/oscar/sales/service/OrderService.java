package com.oscar.sales.service;

import com.oscar.sales.entity.Order;
import com.oscar.sales.entity.OrderItem;
import com.oscar.sales.entity.Quote;
import com.oscar.sales.entity.QuoteItem;
import com.oscar.sales.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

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

        if (quote.isConfirmed()) {
            return "La cotización ya fue confirmada como pedido.";
        }

        Order order = new Order();
        order.setCustomerId(quote.getCustomerId());
        order.setTotal(quote.getTotal());
        order.setCreatedAt(ZonedDateTime.now());
        order.setQuoteId(quote.getId());
        order.setStatus(Order.Status.CREATED);
        order.setModifiedAt(ZonedDateTime.now(ZoneOffset.UTC));

        this.orderRepository.save(order);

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
            orderItem.setCreatedAt(ZonedDateTime.now(ZoneOffset.UTC));

            this.orderItemService.save(orderItem);
        }

        quote.setConfirmed(true);
        quote.setStatus(Quote.Status.CONFIRMED);
        quote.setModifiedAt(ZonedDateTime.now(ZoneOffset.UTC));
        this.quoteService.saveQuote(quote);

        return "Pedido confirmado exitosamente. Total: $" + order.getTotal() +
                ". ID de pedido: " + order.getId();
    }

    public String getOrderStatusSummary(Map<String, Object> args) {
        String orderId = (String) args.get("orderId");
        Order order = this.orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return "No se encontró un pedido con el ID " + orderId;
        }
        List<OrderItem> items = this.orderItemService.findAllByOrderId(orderId);
        return "El estado de tu pedido es: " + order.getStatus() + ". Detalles del pedido: " + items.stream()
                .map(item -> item.getProduct().getName() + " x" + item.getQuantity())
                .reduce((a, b) -> a + ", " + b)
                .orElse("No hay productos en este pedido.");
    }

    public String getOrdersByCustomerIdSummary(String customerId) {
        List<Order> orders =  this.orderRepository.findAllByCustomerId(customerId);
        if (orders.isEmpty()) {
            return "No se encontraron pedidos para el cliente con ID " + customerId;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Pedidos para el cliente con ID ").append(customerId).append(":\n");
        for (Order order : orders) {
            sb.append("- Pedido ID: ").append(order.getId())
                    .append(", Total: $").append(order.getTotal())
                    .append(", Estado: ").append(order.getStatus())
                    .append(", Fecha: ").append(order.getCreatedAt()).append("\n");
        }
        return sb.toString();
    }
}
