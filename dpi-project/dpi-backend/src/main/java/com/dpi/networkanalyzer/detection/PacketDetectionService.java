package com.dpi.networkanalyzer.detection;

import com.dpi.networkanalyzer.dto.ParsedPacketDTO;
import org.springframework.stereotype.Service;

@Service
public class PacketDetectionService {

    public String detectThreat(ParsedPacketDTO packet) {

        int src = packet.getSourcePort();
        int dst = packet.getDestinationPort();

        // ── Skip: no ports = ARP, ICMP ────────────────────────────────────
        if (src == -1 && dst == -1) return null;

        // ── Skip: ALL known safe ports ────────────────────────────────────
        if (src == 443  || dst == 443)  return null; // HTTPS + QUIC (UDP 443)
        if (src == 80   || dst == 80)   return null; // HTTP
        if (src == 53   || dst == 53)   return null; // DNS
        if (src == 5353 || dst == 5353) return null; // mDNS
        if (src == 1900 || dst == 1900) return null; // SSDP
        if (src == 67   || dst == 67)   return null; // DHCP
        if (src == 68   || dst == 68)   return null; // DHCP
        if (src == 123  || dst == 123)  return null; // NTP
        if (src == 22   || dst == 22)   return null; // SSH
        if (src == 21   || dst == 21)   return null; // FTP
        if (src == 25   || dst == 25)   return null; // SMTP
        if (src == 587  || dst == 587)  return null; // SMTP TLS

        // ── Skip: normal outbound ephemeral ports ─────────────────────────
        // Browsers use ports 1024-65535 for outbound connections
        // This is completely normal — NOT a threat
        if (src > 1024 && dst > 1024) return null;

        // ── Real threats only below this line ─────────────────────────────

        // Oversized DNS = possible DNS tunneling (data exfiltration)
        if ("DNS".equalsIgnoreCase(packet.getApplication())
                && packet.getPacketSize() > 500) {
            return "Suspicious DNS — possible tunneling (Size: "
                    + packet.getPacketSize() + ")";
        }

        return null;
    }
}