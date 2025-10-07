package com.hacom.actor;

import com.hacom.grpc.order.OrderProto.CreateOrderRequest;
import com.hacom.grpc.order.OrderProto.CreateOrderResponse;
import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class OrderMessages {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProcessOrder {
        private CreateOrderRequest request;
        private StreamObserver<CreateOrderResponse> responseObserver;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderProcessed {
        private CreateOrderResponse response;
        private StreamObserver<CreateOrderResponse> responseObserver;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderProcessingFailed {
        private String orderId;
        private String errorMessage;
        private StreamObserver<CreateOrderResponse> responseObserver;
    }
}
