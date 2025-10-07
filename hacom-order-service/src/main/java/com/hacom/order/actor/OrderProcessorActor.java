package com.hacom.actor;

import akka.actor.AbstractActor;
import akka.actor.Props;
import akka.event.Logging;
import akka.event.LoggingAdapter;
import com.hacom.grpc.order.OrderProto.*;
import com.hacom.metrics.OrderMetrics;
import com.hacom.model.Order;
import com.hacom.repository.OrderRepository;
import com.hacom.service.SmppClientService;
import lombok.RequiredArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Akka Actor for processing orders asynchronously
 */
@RequiredArgsConstructor
public class OrderProcessorActor extends AbstractActor {

    private final OrderRepository orderRepository;
    private final SmppClientService smppClientService;
    private final OrderMetrics orderMetrics;
    private final LoggingAdapter log = Logging.getLogger(getContext().getSystem(), this);

    public static Props props(OrderRepository orderRepository, SmppClientService smppClientService, OrderMetrics orderMetrics) {
        return Props.create(OrderProcessorActor.class, orderRepository, smppClientService, orderMetrics);
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
                .match(OrderMessages.ProcessOrder.class, this::processOrder)
                .matchAny(msg -> log.warning("Received unknown message: {}", msg))
                .build();
    }

    private void processOrder(OrderMessages.ProcessOrder processOrder) {
        String orderId = processOrder.getRequest().getOrderId();
        log.info("Processing order: {}", orderId);
        
        try {
            Order order = convertToOrder(processOrder.getRequest());
            
            orderRepository.save(order)
                    .doOnSuccess(savedOrder -> {
                        log.info("Order saved: {}", savedOrder.getOrderId());
                        orderMetrics.incrementOrdersProcessed();
                        sendSmsNotification(savedOrder);
                        
                        CreateOrderResponse response = CreateOrderResponse.newBuilder()
                                .setOrderId(savedOrder.getOrderId())
                                .setStatus(convertToGrpcStatus(savedOrder.getStatus()))
                                .setMessage("Order processed successfully")
                                .build();
                        
                        processOrder.getResponseObserver().onNext(response);
                        processOrder.getResponseObserver().onCompleted();
                    })
                    .doOnError(error -> {
                        log.error("Failed to save order {}: {}", orderId, error.getMessage());
                        orderMetrics.incrementOrdersProcessed();
                        
                        CreateOrderResponse response = CreateOrderResponse.newBuilder()
                                .setOrderId(orderId)
                                .setStatus(OrderStatus.CANCELLED)
                                .setMessage("Error processing order: " + error.getMessage())
                                .build();
                        
                        processOrder.getResponseObserver().onNext(response);
                        processOrder.getResponseObserver().onCompleted();
                    })
                    .subscribe();
                    
        } catch (Exception e) {
            log.error("Failed to process order {}: {}", orderId, e.getMessage(), e);
            orderMetrics.incrementOrdersProcessed();
            
            CreateOrderResponse response = CreateOrderResponse.newBuilder()
                    .setOrderId(orderId)
                    .setStatus(OrderStatus.CANCELLED)
                    .setMessage("Error processing order: " + e.getMessage())
                    .build();
            
            processOrder.getResponseObserver().onNext(response);
            processOrder.getResponseObserver().onCompleted();
        }
    }
    
    private Order convertToOrder(CreateOrderRequest request) {
        // Convert items to simple string list
        List<String> items = request.getItemsList().stream()
                .map(item -> String.format("%s:%s:%d:%.2f", 
                    item.getItemId(), 
                    item.getItemName(), 
                    item.getQuantity(), 
                    item.getPrice()))
                .toList();
        
        return Order.builder()
                .orderId(request.getOrderId())
                .customerId(request.getClientId())
                .customerPhoneNumber(request.getClientPhone())
                .status("PENDING")
                .items(items)
                .ts(OffsetDateTime.now())
                .build();
    }
    
    private OrderStatus convertToGrpcStatus(String domainStatus) {
        return switch (domainStatus) {
            case "PENDING" -> OrderStatus.PENDING;
            case "CONFIRMED" -> OrderStatus.CONFIRMED;
            case "PROCESSING" -> OrderStatus.PROCESSING;
            case "SHIPPED" -> OrderStatus.SHIPPED;
            case "DELIVERED" -> OrderStatus.DELIVERED;
            case "CANCELLED" -> OrderStatus.CANCELLED;
            default -> OrderStatus.PENDING;
        };
    }
    
    private void sendSmsNotification(Order order) {
        try {
            String smsMessage = "Your order " + order.getOrderId() + " has been processed";
            String phoneNumber = order.getCustomerPhoneNumber();
            
            log.info("Sending SMS to {} for order {}", phoneNumber, order.getOrderId());
            
            smppClientService.sendSms(phoneNumber, smsMessage)
                    .thenAccept(success -> {
                        if (success) {
                            log.info("SMS delivered to {} for order {}", phoneNumber, order.getOrderId());
                        } else {
                            log.error("SMS delivery failed to {} for order {}", phoneNumber, order.getOrderId());
                        }
                    })
                    .exceptionally(throwable -> {
                        log.error("SMS error for order {}: {}", order.getOrderId(), throwable.getMessage());
                        return null;
                    });
                    
        } catch (Exception e) {
            log.error("SMS notification failed for order {}: {}", order.getOrderId(), e.getMessage());
        }
    }
}
