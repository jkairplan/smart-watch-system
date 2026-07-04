package com.smartwatch.config;

import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class SocketIOConfig {
    @Value("${socketio.host:0.0.0.0}")
    private String host;
    @Value("${socketio.port:9090}")
    private int port;
    @Value("${socketio.max-frame-payload-length:1048576}")
    private int maxFramePayloadLength;

    @Bean
    public SocketIOServer socketIOServer() {
        Configuration config = new Configuration();
        config.setHostname(host);
        config.setPort(port);
        config.setMaxFramePayloadLength(maxFramePayloadLength);
        return new SocketIOServer(config);
    }
}
