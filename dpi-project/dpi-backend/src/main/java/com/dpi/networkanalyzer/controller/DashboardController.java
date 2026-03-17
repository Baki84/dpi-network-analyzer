package com.dpi.networkanalyzer.controller;

import com.dpi.networkanalyzer.service.DashboardService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // ── Protocol breakdown (existing) ─────────────────────────────────────
    // GET http://localhost:8080/dashboard/protocol-breakdown
    @GetMapping("/protocol-breakdown")
    public Map<String, Long> getProtocolBreakdown() {
        return dashboardService.getProtocolBreakdown();
    }

    // ── NEW: Top talkers ──────────────────────────────────────────────────
    //
    // GET http://localhost:8080/dashboard/top-talkers
    //
    // Response example:
    // [
    //   { "ip": "192.168.0.173", "count": 450 },
    //   { "ip": "202.133.51.47", "count": 230 },
    //   { "ip": "8.8.8.8",       "count": 45  },
    //   ...up to 10 entries
    // ]
    //
    @GetMapping("/top-talkers")
    public List<Map<String, Object>> getTopTalkers() {
        return dashboardService.getTopTalkers();

    }

        // ── NEW: Geo IPs ──────────────────────────────────────────────────────
        //
        // GET http://localhost:8080/dashboard/geo-ips
        //
        // Returns list of unique PUBLIC source IPs
        // Private IPs (192.168.x.x etc.) are already filtered out
        //
        // Response example:
        // [
        //   "13.32.251.86",
        //   "162.159.129.53",
        //   "162.247.243.29",
        //   "3.232.150.97",
        //   "202.133.51.47"
        // ]
        //
        // Frontend then calls ip-api.com for each IP:
        // GET http://ip-api.com/json/13.32.251.86
        // → { "lat": 37.751, "lon": -97.822, "city": "...", "country": "US" }
        // → plots a dot on the world map at that location
        //
        @GetMapping("/geo-ips")
        public List<String> getGeoIps() {
            return dashboardService.getPublicIps();
        }
    }
