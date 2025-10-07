package com.hacom.service;

import akka.actor.ActorRef;
import com.hacom.actor.OrderMessages;
import com.hacom.grpc.order.OrderProto.*;
import com.hacom.grpc.order.OrderServiceGrpc;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.stereotype.Service;

/**
 * gRPC service implementation for Order operations
 */
@Slf4j
@Service
@GrpcService
@RequiredArgsConstructor
public class OrderGrpcService extends OrderServiceGrpc.OrderServiceImplBase {

    private final ActorRef orderProcessorActor;

    @Override
    public void createOrder(CreateOrderRequest request, StreamObserver<CreateOrderResponse> responseObserver) {
        String orderId = request.getOrderId();
        log.info("gRPC request received: orderId={}, clientId={}", orderId, request.getClientId());
        
        try {
            OrderMessages.ProcessOrder processOrderMessage = new OrderMessages.ProcessOrder(
                    request, 
                    responseObserver
            );
            
            orderProcessorActor.tell(processOrderMessage, ActorRef.noSender());
            log.info("Order delegated to actor: {}", orderId);
            
        } catch (Exception e) {
            log.error("gRPC delegation failed for order {}: {}", orderId, e.getMessage());
            
            CreateOrderResponse response = CreateOrderResponse.newBuilder()
                    .setOrderId(orderId)
                    .setStatus(OrderStatus.CANCELLED)
                    .setMessage("Error processing request: " + e.getMessage())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }
}
