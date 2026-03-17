package com.dpi.networkanalyzer.config;

import com.dpi.networkanalyzer.websocket.ThreatAlertWebSocketHandler;
import com.dpi.networkanalyzer.websocket.TrafficStatsWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final ThreatAlertWebSocketHandler alertHandler;
    private final TrafficStatsWebSocketHandler statsHandler;

    public WebSocketConfig(ThreatAlertWebSocketHandler alertHandler,
                           TrafficStatsWebSocketHandler statsHandler) {
        this.alertHandler = alertHandler;
        this.statsHandler = statsHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {

        // Existing — threat alerts
        registry.addHandler(alertHandler, "/ws/alerts")
                .setAllowedOrigins("*");

        // New — live traffic stats every 1 second
        registry.addHandler(statsHandler, "/ws/stats")
                .setAllowedOrigins("*");

        System.out.println("WebSocket endpoints registered: /ws/alerts, /ws/stats");
    }
}