package com.hacom.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class SmppClientService {

    @Value("${sms.service.url:http://localhost:9899}")
    private String smsServiceUrl;

    private final WebClient webClient;

    public SmppClientService() {
        this.webClient = WebClient.builder().build();
    }

    @PostConstruct
    public void initialize() {
        log.info("SMS Service: Initialized for microservice at {}", smsServiceUrl);
    }

    public CompletableFuture<Boolean> sendSms(String phoneNumber, String message) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.info("SMS Service: Sending SMS to {} via SMS microservice", phoneNumber);
                
                String response = webClient.post()
                        .uri(smsServiceUrl + "/api/sms/send")
                        .bodyValue(new SmsRequest(phoneNumber, message))
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
                
                boolean success = response != null && response.contains("successfully");
                log.info("SMS Service: SMS {} to {}", success ? "sent successfully" : "failed", phoneNumber);
                return success;
                
            } catch (Exception e) {
                log.error("SMS Service: SMS failed to {}: {}", phoneNumber, e.getMessage());
                return false;
            }
        });
    }

    private static class SmsRequest {
        private final String phoneNumber;
        private final String message;

        public SmsRequest(String phoneNumber, String message) {
            this.phoneNumber = phoneNumber;
            this.message = message;
        }

        public String getPhoneNumber() { return phoneNumber; }
        public String getMessage() { return message; }
    }
}
