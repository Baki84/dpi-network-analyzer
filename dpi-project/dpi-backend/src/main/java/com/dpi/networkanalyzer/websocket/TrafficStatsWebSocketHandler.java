package com.dpi.networkanalyzer.websocket;

import com.dpi.networkanalyzer.service.TrafficStatsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Component
public class TrafficStatsWebSocketHandler extends TextWebSocketHandler {

    // All connected frontend sessions
    private static final Set<WebSocketSession> sessions =
            Collections.synchronizedSet(new java.util.HashSet<>());

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final TrafficStatsService statsService;

    public TrafficStatsWebSocketHandler(TrafficStatsService statsService) {
        this.statsService = statsService;
    }

    // ── Start broadcaster on app startup ──────────────────────────────────
    // @PostConstruct runs this method automatically after Spring starts
    // Creates a background thread that fires every 1 second
    @PostConstruct
    public void startBroadcaster() {

        Thread broadcaster = new Thread(() -> {
            while (true) {
                try {
                    // Wait 1 second
                    Thread.sleep(1000);

                    // Get current packet rate and update history
                    int rate = statsService.flushAndGetRate();

                    // Build the JSON payload to send to frontend
                    // {
                    //   "type": "TRAFFIC_STATS",
                    //   "currentRate": 15,
                    //   "history": [5, 8, 12, 15, ...]
                    // }
                    Map<String, Object> payload = new LinkedHashMap<>();
                    payload.put("type", "TRAFFIC_STATS");
                    payload.put("currentRate", rate);
                    payload.put("history", statsService.getHistory());

                    String json = mapper.writeValueAsString(payload);

                    // Send to all connected sessions
                    synchronized (sessions) {
                        for (WebSocketSession session : sessions) {
                            if (session.isOpen()) {
                                session.sendMessage(new TextMessage(json));
                            }
                        }
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        // Daemon thread = stops automatically when app stops
        broadcaster.setDaemon(true);
        broadcaster.start();
        System.out.println("Traffic stats broadcaster started — pushing every 1 second.");
    }

    // ── New client connects ───────────────────────────────────────────────
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        System.out.println("Stats WebSocket connected: " + session.getId());

        // Send full 60-second history immediately on connect
        // So the chart isn't empty when frontend first loads
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "TRAFFIC_STATS");
        payload.put("currentRate", statsService.getCurrentRate());
        payload.put("history", statsService.getHistory());

        session.sendMessage(new TextMessage(mapper.writeValueAsString(payload)));
    }

    // ── Client disconnects ────────────────────────────────────────────────
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        System.out.println("Stats WebSocket disconnected: " + session.getId());
    }
}