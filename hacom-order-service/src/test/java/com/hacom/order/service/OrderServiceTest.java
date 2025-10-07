package com.hacom.order.service;

import com.hacom.repository.OrderRepository;
import com.hacom.model.Order;
import com.hacom.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Unit tests for OrderService
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void testGetOrderStatus_WhenOrderExists() {
        // Given
        String orderId = "123";
        Order order = Order.builder()
                .orderId(orderId)
                .status("PENDING")
                .build();
        
        when(orderRepository.findByOrderId(anyString())).thenReturn(Mono.just(order));

        // When
        Mono<String> result = orderService.getOrderStatus(orderId);

        // Then
        StepVerifier.create(result)
                .expectNext("PENDING")
                .verifyComplete();
    }

    @Test
    void testGetOrderStatus_WhenOrderNotFound() {
        // Given
        String orderId = "999";
        when(orderRepository.findByOrderId(anyString())).thenReturn(Mono.empty());

        // When
        Mono<String> result = orderService.getOrderStatus(orderId);

        // Then
        StepVerifier.create(result)
                .expectNext("NOT_FOUND")
                .verifyComplete();
    }
}
