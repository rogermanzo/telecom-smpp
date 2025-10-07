package com.hacom.controller;

import com.hacom.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;

/**
 * REST Controller for order operations
 */
@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    
    /**
     * Get order status by ID
     */
    @GetMapping("/{orderId}/status")
    public Mono<String> getOrderStatus(@PathVariable String orderId) {
        log.info("Getting status for order: {}", orderId);
        return orderService.getOrderStatus(orderId);
    }
    
    /**
     * Get total orders by date range
     */
    @GetMapping("/count")
    public Mono<Long> getTotalOrdersByDateRange(
            @RequestParam OffsetDateTime startDate,
            @RequestParam OffsetDateTime endDate) {
        
        log.info("Getting total orders from {} to {}", startDate, endDate);
        
        return orderService.getTotalOrdersByDateRange(startDate, endDate);
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("Order Service is running");
    }
}