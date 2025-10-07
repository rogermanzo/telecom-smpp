package com.hacom.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * Simple metrics for order processing - only one counter as required
 */
@Component
public class OrderMetrics {
    
    private final Counter ordersProcessedCounter;
    
    public OrderMetrics(MeterRegistry meterRegistry) {
        this.ordersProcessedCounter = Counter.builder("hacom_orders_processed_total")
                .description("Total number of orders processed by Hacom service")
                .register(meterRegistry);
    }
    
    public void incrementOrdersProcessed() {
        ordersProcessedCounter.increment();
    }
}