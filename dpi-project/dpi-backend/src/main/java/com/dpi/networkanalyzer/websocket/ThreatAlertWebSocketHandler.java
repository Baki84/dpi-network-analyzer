package com.dpi.networkanalyzer.websocket;

import com.dpi.networkanalyzer.model.ThreatAlert;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Component
public class ThreatAlertWebSocketHandler extends TextWebSocketHandler {

    private static final Set<WebSocketSession> sessions =
            Collections.synchronizedSet(new java.util.HashSet<>());

    // Store missed alerts so new clients get them on connect
    private static final List<ThreatAlert> missedAlerts =
            Collections.synchronizedList(new ArrayList<>());

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
            .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        System.out.println("WebSocket connected: " + session.getId());

        // Replay all missed alerts to the newly connected client
        synchronized (missedAlerts) {
            for (ThreatAlert alert : missedAlerts) {
                try {
                    String json = mapper.writeValueAsString(alert);
                    session.sendMessage(new TextMessage(json));
                    System.out.println("Replayed missed alert to new session: " + session.getId());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        System.out.println("WebSocket disconnected: " + session.getId());
    }

    public void sendAlert(ThreatAlert alert) {
        try {
            // Always store the alert so future clients can receive it
            missedAlerts.add(alert);

            String json = mapper.writeValueAsString(alert);

            System.out.println("Sending WebSocket alert: " + json);
            System.out.println("Connected sessions: " + sessions.size());

            synchronized (sessions) {
                for (WebSocketSession session : sessions) {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(json));
                        System.out.println("Alert sent to session: " + session.getId());
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}