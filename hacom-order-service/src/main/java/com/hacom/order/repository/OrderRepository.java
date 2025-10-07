package com.hacom.repository;

import com.hacom.model.Order;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;

@Repository
public interface OrderRepository extends ReactiveMongoRepository<Order, ObjectId> {
    
    Mono<Order> findByOrderId(String orderId);
    Mono<Long> countByTsBetween(OffsetDateTime startDate, OffsetDateTime endDate);
}
