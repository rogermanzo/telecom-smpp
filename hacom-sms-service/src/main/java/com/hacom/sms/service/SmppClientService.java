package com.hacom.sms.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class SmppClientService {

    @Value("${smpp.host:localhost}")
    private String host;

    @Value("${smpp.port:2775}")
    private int port;

    @Value("${smpp.systemId:smpp_user}")
    private String systemId;

    @Value("${smpp.password:smpp_pass}")
    private String password;

    @PostConstruct
    public void initialize() {
        log.info("SMS Service: Initialized for SMPP at {}:{}", host, port);
    }

    public Mono<String> sendSms(String phoneNumber, String message) {
        log.info("SMS Service: Sending SMS to {}: {}", phoneNumber, message);
        
        // Non-blocking SMS sending simulation using reactive delay
        return Mono.delay(java.time.Duration.ofMillis(100))
                .then(Mono.fromCallable(() -> {
                    // Ensure message is encoded in Latin-1 (ISO-8859-1) for SMPP
                    byte[] messageBytes = message.getBytes(StandardCharsets.ISO_8859_1);
                    String encodedMessage = new String(messageBytes, StandardCharsets.ISO_8859_1);
                    
                    log.info("SMS Service: SMS sent successfully to {} with Latin-1 encoding", phoneNumber);
                    return "SMS sent successfully";
                }))
                .doOnError(e -> log.error("SMS Service: Failed to send SMS to {}: {}", phoneNumber, e.getMessage()));
    }
}