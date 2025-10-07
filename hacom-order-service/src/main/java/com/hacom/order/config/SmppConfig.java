package com.hacom.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * SMPP configuration properties
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "smpp")
public class SmppConfig {
    
    private String host = "localhost";
    private int port = 2775;
    private String systemId = "smpp_user";
    private String password = "smpp_pass";
    private String systemType = "SMPP";
    private byte interfaceVersion = 0x34;
    private String bindType = "BIND_TRANSCEIVER";
    private int timeout = 5000;
    private int reconnectInterval = 5000;
}
