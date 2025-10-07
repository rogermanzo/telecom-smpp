package com.hacom.sms.controller;

import com.hacom.sms.service.SmppClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/sms")
public class SmsController {

    @Autowired
    private SmppClientService smppClientService;

    /**
     * Send SMS
     */
    @PostMapping("/send")
    public Mono<String> sendSms(@RequestParam String phoneNumber, @RequestParam String message) {
        log.info("SMS API: Sending SMS to {}: {}", phoneNumber, message);
        
        return smppClientService.sendSms(phoneNumber, message)
                .doOnNext(result -> log.info("SMS API: Result: {}", result));
    }

    /**
     * Test SMS endpoint
     */
    @GetMapping("/test")
    public Mono<String> testSms() {
        log.info("SMS API: Testing SMS service");
        return smppClientService.sendSms("+1234567890", "Test SMS from Hacom SMS Service");
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("SMS Service is running");
    }
}