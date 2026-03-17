package com.dpi.networkanalyzer.parser;

import com.dpi.networkanalyzer.dto.ParsedPacketDTO;
import com.dpi.networkanalyzer.model.Packet;

public class PacketParser {

    public ParsedPacket parse(Packet packet) {
        ParsedPacket parsed = new ParsedPacket();

        parsed.setSourceIp(packet.getSourceIp());
        parsed.setDestinationIp(packet.getDestinationIp());
        parsed.setProtocol(packet.getProtocol());
        parsed.setPacketSize(packet.getPacketSize());
        parsed.setSourcePort(packet.getSourcePort()); // add ports in Packet model!
        parsed.setDestinationPort(packet.getDestinationPort());

        // Determine application based on ports
        parsed.setApplication(getApplicationFromPort(parsed.getSourcePort(), parsed.getDestinationPort()));

        // Check if payload is encrypted
        parsed.setEncrypted(isPayloadEncrypted(packet.getPayload()));

        return parsed;
    }

    private String getApplicationFromPort(int srcPort, int dstPort) {
        if (srcPort == 443 || dstPort == 443) return "HTTPS";
        if (srcPort == 80 || dstPort == 80) return "HTTP";
        if (srcPort == 53 || dstPort == 53) return "DNS";
        return "UNKNOWN";
    }

    private boolean isPayloadEncrypted(String payload) {
        if (payload == null || payload.isEmpty()) return false;
        return payload.contains("Encrypted") || payload.length() > 100;
    }

    // Convert ParsedPacket → DTO
    public static ParsedPacketDTO toDTO(ParsedPacket parsed) {
        ParsedPacketDTO dto = new ParsedPacketDTO();

        dto.setSourceIp(parsed.getSourceIp());
        dto.setDestinationIp(parsed.getDestinationIp());
        dto.setProtocol(parsed.getProtocol());
        dto.setPacketSize(parsed.getPacketSize());

        dto.setSourcePort(parsed.getSourcePort());
        dto.setDestinationPort(parsed.getDestinationPort());

        dto.setApplication(parsed.getApplication());
        dto.setEncrypted(parsed.isEncrypted());

        return dto;
    }
}