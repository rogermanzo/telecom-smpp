package com.hacom.service;

import com.hacom.metrics.OrderMetrics;
import com.hacom.model.Order;
import com.hacom.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;

/**
 * Service for processing orders
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderMetrics orderMetrics;
    private final OrderRepository orderRepository;
    
    /**
     * Get order status by ID
     */
    public Mono<String> getOrderStatus(String orderId) {
        log.info("Getting status for order: {}", orderId);
        return orderRepository.findByOrderId(orderId)
                .map(Order::getStatus)
                .switchIfEmpty(Mono.just("NOT_FOUND"));
    }
    
    /**
     * Get total orders count for date range
     */
    public Mono<Long> getTotalOrdersByDateRange(OffsetDateTime startDate, OffsetDateTime endDate) {
        log.info("Getting total orders from {} to {}", startDate, endDate);
        return orderRepository.countByTsBetween(startDate, endDate);
    }
}
