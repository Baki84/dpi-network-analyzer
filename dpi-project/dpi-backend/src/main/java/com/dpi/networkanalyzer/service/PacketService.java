package com.dpi.networkanalyzer.service;

import com.dpi.networkanalyzer.detection.PacketDetectionService;
import com.dpi.networkanalyzer.dto.ParsedPacketDTO;
import com.dpi.networkanalyzer.model.Packet;
import com.dpi.networkanalyzer.model.ThreatAlert;
import com.dpi.networkanalyzer.parser.PacketParser;
import com.dpi.networkanalyzer.repository.PacketRepository;
import com.dpi.networkanalyzer.repository.ThreatAlertRepository;
import com.dpi.networkanalyzer.websocket.ThreatAlertWebSocketHandler;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PacketService {

    private final PacketRepository packetRepository;
    private final PacketDetectionService detectionService;
    private final ThreatAlertRepository threatAlertRepository;
    private final ThreatAlertWebSocketHandler webSocketHandler;
    private final EmailService emailService;
    private final TrafficStatsService statsService;
    private final PacketParser packetParser = new PacketParser();

    public PacketService(PacketRepository packetRepository,
                         PacketDetectionService detectionService,
                         ThreatAlertRepository threatAlertRepository,
                         ThreatAlertWebSocketHandler webSocketHandler,
                         EmailService emailService,TrafficStatsService statsService) {
        this.packetRepository = packetRepository;
        this.detectionService = detectionService;
        this.threatAlertRepository = threatAlertRepository;
        this.webSocketHandler = webSocketHandler;
        this.emailService = emailService;
        this.statsService = statsService;
    }

    // ── Save raw packet ───────────────────────────────────────────────────
    public Packet save(Packet packet) {
        return packetRepository.save(packet);
    }

    // ── Save + parse + detect threats ────────────────────────────────────
    public ParsedPacketDTO saveAndParse(Packet packet) {
        packet.setCapturedAt(LocalDateTime.now());
        Packet savedPacket = packetRepository.save(packet);
        statsService.increment();
        return parsePacket(savedPacket);
    }

    // ── Get all packets ───────────────────────────────────────────────────
    public List<Packet> getAllPackets() {
        return packetRepository.findAll();
    }

    // ── Get all parsed ────────────────────────────────────────────────────
    public List<ParsedPacketDTO> getAllParsedPackets() {
        return packetRepository.findAll()
                .stream()
                .map(this::parsePacket)
                .collect(Collectors.toList());
    }

    // ── Parse by ID ───────────────────────────────────────────────────────
    public ParsedPacketDTO parseAndConvertPacket(UUID packetId) {
        Packet packet = packetRepository.findById(packetId)
                .orElseThrow(() -> new RuntimeException("Packet not found"));
        return parsePacket(packet);
    }

    // ── NEW: Filter packets ───────────────────────────────────────────────
    //
    // Converts empty strings to null before passing to repository.
    // This is important because JPQL checks ":param IS NULL"
    // but an empty string "" is NOT null — so "IS NULL" would be false
    // and the filter would not be skipped as intended.
    //
    // Example:
    //   filterPackets("TCP", "", "", null, 443, null, null)
    //   → protocol filter applied, srcIp/dstIp skipped, dstPort=443 applied
    //
    public List<Packet> filterPackets(
            String protocol,
            String srcIp,
            String dstIp,
            Integer srcPort,
            Integer dstPort,
            LocalDateTime from,
            LocalDateTime to
    ) {
        return packetRepository.filterPackets(
                nullIfBlank(protocol),
                nullIfBlank(srcIp),
                nullIfBlank(dstIp),
                srcPort,   // already null if not provided
                dstPort,
                from,
                to
        );
    }

    // ── Cleanup ───────────────────────────────────────────────────────────
    public void deleteOldPackets(int days) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(days);
        packetRepository.deleteByCapturedAtBefore(cutoffTime);
        System.out.println("Old packets deleted before: " + cutoffTime);
    }

    // ── Helper ────────────────────────────────────────────────────────────
    // Converts "" or "  " to null so JPQL IS NULL check works correctly
    private String nullIfBlank(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    // ── Core: parse + detect + alert ─────────────────────────────────────
    private ParsedPacketDTO parsePacket(Packet packet) {
        ParsedPacketDTO dto = PacketParser.toDTO(packetParser.parse(packet));

        System.out.println("Application: " + dto.getApplication());
        System.out.println("Protocol: " + dto.getProtocol());
        System.out.println("Packet size: " + dto.getPacketSize());

        String threatMessage = detectionService.detectThreat(dto);
        System.out.println("Threat detection result: " + threatMessage);

        if (threatMessage != null) {
            System.out.println("THREAT DETECTED!");

            ThreatAlert alert = new ThreatAlert();
            alert.setSourceIp(dto.getSourceIp());
            alert.setDestinationIp(dto.getDestinationIp());
            alert.setThreatMessage(threatMessage);
            alert.setDetectedAt(LocalDateTime.now());

            threatAlertRepository.save(alert);
            System.out.println("Alert saved in database");

            webSocketHandler.sendAlert(alert);
            System.out.println("WebSocket alert sent");

            emailService.sendThreatAlertEmail(
                    dto.getSourceIp(),
                    dto.getDestinationIp(),
                    threatMessage
            );
            System.out.println("Email alert sent");
        } else {
            System.out.println("No threat detected.");
        }

        return dto;
    }
}