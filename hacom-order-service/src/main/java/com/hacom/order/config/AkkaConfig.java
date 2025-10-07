package com.hacom.config;

import akka.actor.ActorRef;
import akka.actor.ActorSystem;
import com.hacom.actor.OrderProcessorActor;
import com.hacom.metrics.OrderMetrics;
import com.hacom.repository.OrderRepository;
import com.hacom.service.SmppClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PreDestroy;

/**
 * Akka Actors system configuration
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class AkkaConfig {

    private final OrderRepository orderRepository;
    private final SmppClientService smppClientService;
    private final OrderMetrics orderMetrics;
    private ActorSystem actorSystem;

    @Bean
    public ActorSystem actorSystem() {
        log.info("Akka: Initializing actor system");
        actorSystem = ActorSystem.create("hacom-actor-system");
        return actorSystem;
    }

    @Bean
    public ActorRef orderProcessorActor(ActorSystem actorSystem) {
        log.info("Akka: Creating OrderProcessorActor");
        return actorSystem.actorOf(
                OrderProcessorActor.props(orderRepository, smppClientService, orderMetrics),
                "order-processor"
        );
    }

    @PreDestroy
    public void shutdown() {
        if (actorSystem != null) {
            log.info("Akka: Shutting down actor system");
            actorSystem.terminate();
        }
    }
}
