package com.oscar.sales.service;

import com.oscar.sales.entity.OrderItem;
import com.oscar.sales.repository.OrderItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;

    public OrderItemService(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional
    public OrderItem save(OrderItem orderItem) {
        return this.orderItemRepository.save(orderItem);
    }

    @Transactional(readOnly = true)
    public List<OrderItem> findAllByOrderId(String orderId) {
        return this.orderItemRepository.findAllByOrderId(orderId);
    }

}
