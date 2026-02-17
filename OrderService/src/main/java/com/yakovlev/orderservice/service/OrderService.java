package com.yakovlev.orderservice.service;

import com.yakovlev.orderservice.dto.OrderDto;
import com.yakovlev.orderservice.dto.OrderRequest;
import com.yakovlev.orderservice.entity.Order;
import com.yakovlev.orderservice.enums.OrderStatus;
import com.yakovlev.orderservice.kafka.OrderProducer;
import com.yakovlev.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;

    @Transactional
    public OrderDto createOrder(OrderRequest request) {
        log.info("Creating new order for user: {}", request.getUserId());

        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setProductName(request.getProductName());
        order.setQuantity(request.getQuantity());
        order.setPrice(request.getPrice());
        order.setStatus(OrderStatus.CREATED);

        Order savedOrder = orderRepository.save(order);
        log.info("Order created in database with ID: {}", savedOrder.getOrderId());

        OrderDto orderDto = convertToDto(savedOrder);
        orderProducer.sendOrder(orderDto);

        return orderDto;
    }

    @Transactional
    public OrderDto updateOrderStatus(Long orderId, OrderStatus status) {
        log.info("Updating order status: {} to {}", orderId, status);

        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);

        return convertToDto(updatedOrder);
    }

    public OrderDto getOrder(Long orderId) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        return convertToDto(order);
    }

    private OrderDto convertToDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setOrderId(order.getOrderId());
        dto.setUserId(order.getUserId());
        dto.setProductName(order.getProductName());
        dto.setQuantity(order.getQuantity());
        dto.setPrice(order.getPrice());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        return dto;
    }
}