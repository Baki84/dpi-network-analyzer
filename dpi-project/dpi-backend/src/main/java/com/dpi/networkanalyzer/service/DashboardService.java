package com.dpi.networkanalyzer.service;

import com.dpi.networkanalyzer.repository.PacketRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final PacketRepository packetRepository;

    public DashboardService(PacketRepository packetRepository) {
        this.packetRepository = packetRepository;
    }

    // ── Protocol breakdown ────────────────────────────────────────────────
    //
    // Converts the raw Object[][] from the DB query
    // into a clean Map<String, Long> for the frontend
    //
    // Input from DB:
    //   [["TCP", 450], ["UDP", 230], ["ARP", 45]]
    //
    // Output to frontend:
    //   { "TCP": 450, "UDP": 230, "ARP": 45 }
    //
    public Map<String, Long> getProtocolBreakdown() {

        List<Object[]> results = packetRepository.countByProtocol();

        // LinkedHashMap preserves insertion order
        // so the response always comes out in the same order
        Map<String, Long> breakdown = new LinkedHashMap<>();

        for (Object[] row : results) {
            // row[0] = protocol name e.g. "TCP"
            // row[1] = count e.g. 450
            String protocol = (String) row[0];
            Long count = (Long) row[1];

            // Handle null protocol — some packets may have null protocol
            if (protocol == null) protocol = "Unknown";

            breakdown.put(protocol, count);
        }

        return breakdown;
    }

    // ── NEW: Top talkers ──────────────────────────────────────────────────
    //
    // Returns top 10 IPs by packet count
    //
    // Output format — list of maps, each map has:
    //   "ip"    → the source IP address
    //   "count" → how many packets came from that IP
    //
    // Example:
    // [
    //   { "ip": "192.168.0.173", "count": 450 },
    //   { "ip": "202.133.51.47", "count": 230 },
    //   { "ip": "8.8.8.8",       "count": 45  }
    // ]
    //
    public List<Map<String, Object>> getTopTalkers() {

        List<Object[]> results = packetRepository.findTopTalkers();

        List<Map<String, Object>> topTalkers = new ArrayList<>();

        // Take only top 10
        int limit = Math.min(results.size(), 10);

        for (int i = 0; i < limit; i++) {
            Object[] row = results.get(i);

            String ip = (String) row[0];
            Long count = (Long) row[1];

            // LinkedHashMap preserves key order: ip first, count second
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("ip", ip);
            entry.put("count", count);

            topTalkers.add(entry);
        }

        return topTalkers;
    }

    // ── NEW: Geo IPs ──────────────────────────────────────────────────────
    //
    // Returns unique PUBLIC IPs only — filtered list for Geo-IP mapping
    //
    // Private/local IPs are useless for geo mapping because they have
    // no real-world location. We filter them out here:
    //
    //   192.168.x.x  → private home/office network
    //   10.x.x.x     → private corporate network
    //   172.16-31.x  → private network
    //   127.x.x.x    → localhost
    //   0.0.0.0      → invalid/unknown
    //   N/A          → not captured
    //   fe80::       → IPv6 link-local
    //   ff02::       → IPv6 multicast
    //
    // Only public IPs remain — these can be looked up on ip-api.com
    // to get country, city, latitude, longitude for the world map
    //
    public List<String> getPublicIps() {

        List<String> allIps = packetRepository.findDistinctSourceIps();

        return allIps.stream()
                .filter(ip -> ip != null)
                .filter(ip -> !ip.equals("N/A"))
                .filter(ip -> !ip.equals("0.0.0.0"))
                .filter(ip -> !ip.startsWith("192.168.")) // private
                .filter(ip -> !ip.startsWith("10."))      // private
                .filter(ip -> !ip.startsWith("172.16."))  // private
                .filter(ip -> !ip.startsWith("172.17."))  // private
                .filter(ip -> !ip.startsWith("172.18."))  // private
                .filter(ip -> !ip.startsWith("172.19."))  // private
                .filter(ip -> !ip.startsWith("172.2"))    // private 172.20-29
                .filter(ip -> !ip.startsWith("172.30."))  // private
                .filter(ip -> !ip.startsWith("172.31."))  // private
                .filter(ip -> !ip.startsWith("127."))     // localhost
                .filter(ip -> !ip.startsWith("fe80"))     // IPv6 link-local
                .filter(ip -> !ip.startsWith("ff"))       // IPv6 multicast
                .filter(ip -> !ip.startsWith("::"))       // IPv6 loopback
                .limit(50)  // max 50 — ip-api.com free tier limit is 45/min
                .collect(Collectors.toList());
    }
}