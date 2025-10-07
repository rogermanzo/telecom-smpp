package com.hacom.order.controller;

import com.hacom.controller.OrderController;
import com.hacom.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Unit tests for OrderController
 */
@WebFluxTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private OrderService orderService;

    @Test
    void testGetOrderStatus() {
        // Given
        String orderId = "123";
        String expectedStatus = "PENDING";
        when(orderService.getOrderStatus(anyString())).thenReturn(Mono.just(expectedStatus));

        // When & Then
        webTestClient.get()
                .uri("/api/orders/{orderId}/status", orderId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo(expectedStatus);
    }

    @Test
    void testHealthEndpoint() {
        // When & Then
        webTestClient.get()
                .uri("/api/orders/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo("Order Service is running");
    }
}
