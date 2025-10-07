package com.hacom.sms.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.netty.NettyReactiveWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class WebFluxConfig implements WebServerFactoryCustomizer<NettyReactiveWebServerFactory> {

    @Value("${smsPort}")
    private int smsPort;

    @Override
    public void customize(NettyReactiveWebServerFactory factory) {
        factory.setPort(smsPort);
        log.info("SMS Service WebFlux configured programmatically on port: {}", smsPort);
    }
}