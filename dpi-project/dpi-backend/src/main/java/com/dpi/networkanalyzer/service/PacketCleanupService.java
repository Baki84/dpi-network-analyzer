package com.dpi.networkanalyzer.service;

import com.dpi.networkanalyzer.repository.PacketRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PacketCleanupService {

    private final PacketRepository packetRepository;

    public PacketCleanupService(PacketRepository packetRepository) {
        this.packetRepository = packetRepository;
    }

    // ── Preview: how many packets WOULD be deleted ────────────────────────
    //
    // Called BEFORE actual delete — shows user what will happen
    // Frontend uses this to show a confirmation message like:
    // "1,234 packets older than 7 days will be deleted"
    //
    public Map<String, Object> preview(int days) {

        // Calculate the cutoff date
        // e.g. days=7 → cutoff = now minus 7 days
        LocalDateTime cutoff = LocalDateTime.now().minusDays(days);

        // Count how many packets are older than cutoff
        long count = packetRepository.countOlderThan(cutoff);

        // Build response map
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("days", days);
        result.put("cutoffDate", cutoff.toString());
        result.put("packetsToDelete", count);
        result.put("message", count + " packets older than "
                + days + " days will be deleted.");

        return result;
    }

    // ── Execute: actually delete the packets ──────────────────────────────
    //
    // Called AFTER user confirms
    // Returns how many were actually deleted
    //
    public Map<String, Object> execute(int days) {

        LocalDateTime cutoff = LocalDateTime.now().minusDays(days);

        // Count first so we can report back how many were deleted
        long countBefore = packetRepository.countOlderThan(cutoff);

        // Delete all packets older than cutoff
        packetRepository.deleteByCapturedAtBefore(cutoff);

        System.out.println("[Cleanup] Deleted " + countBefore
                + " packets older than " + days + " days.");

        // Build response map
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("days", days);
        result.put("cutoffDate", cutoff.toString());
        result.put("deletedCount", countBefore);
        result.put("message", "Successfully deleted " + countBefore
                + " packets older than " + days + " days.");

        return result;
    }
}