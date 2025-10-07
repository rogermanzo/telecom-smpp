package com.hacom.service;

import com.hacom.dto.OrderCountResponse;
import com.hacom.dto.OrderStatusResponse;
import com.hacom.model.Order;
import com.hacom.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderQueryService {

    private final OrderRepository orderRepository;

    public Mono<OrderStatusResponse> getOrderStatus(String orderId) {
        log.info("Query: Getting order status for {}", orderId);
        
        return orderRepository.findByOrderId(orderId)
                .map(this::convertToOrderStatusResponse)
                .doOnSuccess(response -> log.info("Query: Order status found for {}", orderId))
                .doOnError(error -> log.error("Query: Order status failed for {}: {}", orderId, error.getMessage()));
    }

    public Mono<OrderCountResponse> getOrderCountByDateRange(OffsetDateTime startDate, OffsetDateTime endDate) {
        log.info("Query: Getting order count from {} to {}", startDate, endDate);
        
        return orderRepository.countByTsBetween(startDate, endDate)
                .map(count -> OrderCountResponse.builder()
                        .totalOrders(count)
                        .startDate(startDate)
                        .endDate(endDate)
                        .message("Total orders found in date range")
                        .build())
                .doOnSuccess(response -> log.info("Query: Order count completed: {} orders", response.getTotalOrders()))
                .doOnError(error -> log.error("Query: Order count failed: {}", error.getMessage()));
    }

    private OrderStatusResponse convertToOrderStatusResponse(Order order) {
        return OrderStatusResponse.builder()
                .orderId(order.getOrderId())
                .customerId(order.getCustomerId())
                .customerPhoneNumber(order.getCustomerPhoneNumber())
                .status(order.getStatus())
                .timestamp(order.getTs())
                .message("Order status retrieved successfully")
                .build();
    }
}
