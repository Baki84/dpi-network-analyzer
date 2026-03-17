package com.dpi.networkanalyzer.controller;

import com.dpi.networkanalyzer.service.PacketCleanupService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/packets/cleanup")
@CrossOrigin(origins = "*")
public class PacketCleanupController {

    private final PacketCleanupService cleanupService;

    public PacketCleanupController(PacketCleanupService cleanupService) {
        this.cleanupService = cleanupService;
    }

    // ── Preview endpoint ──────────────────────────────────────────────────
    //
    // Shows how many packets WILL be deleted without actually deleting
    //
    // URL: GET /packets/cleanup/preview?days=7
    //
    // Response example:
    // {
    //   "days": 7,
    //   "cutoffDate": "2026-03-08T14:00:00",
    //   "packetsToDelete": 1234,
    //   "message": "1234 packets older than 7 days will be deleted."
    // }
    //
    @GetMapping("/preview")
    public Map<String, Object> preview(
            @RequestParam(defaultValue = "7") int days
            // defaultValue = "7" means if user doesn't provide days,
            // it defaults to 7 days automatically
    ) {
        return cleanupService.preview(days);
    }

    // ── Execute endpoint ──────────────────────────────────────────────────
    //
    // Actually deletes packets older than given days
    //
    // URL: DELETE /packets/cleanup?days=7
    //
    // Response example:
    // {
    //   "days": 7,
    //   "cutoffDate": "2026-03-08T14:00:00",
    //   "deletedCount": 1234,
    //   "message": "Successfully deleted 1234 packets older than 7 days."
    // }
    //
    @DeleteMapping
    public Map<String, Object> execute(
            @RequestParam(defaultValue = "7") int days
    ) {
        return cleanupService.execute(days);
    }
}