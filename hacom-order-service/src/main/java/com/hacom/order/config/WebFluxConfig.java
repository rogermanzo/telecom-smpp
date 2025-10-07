package com.hacom.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.netty.NettyReactiveWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class WebFluxConfig implements WebServerFactoryCustomizer<NettyReactiveWebServerFactory> {

    @Value("${apiPort}")
    private int apiPort;

    @Override
    public void customize(NettyReactiveWebServerFactory factory) {
        factory.setPort(apiPort);
        log.info("WebFlux configured programmatically on port: {}", apiPort);
    }
}
