package com.dpi.networkanalyzer.service;

import com.dpi.networkanalyzer.model.Packet;
import com.dpi.networkanalyzer.repository.PacketRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PacketExportService {

    private final PacketRepository packetRepository;

    public PacketExportService(PacketRepository packetRepository) {
        this.packetRepository = packetRepository;
    }

    public String exportPacketsToCSV() {

        List<Packet> packets = packetRepository.findAll();

        StringBuilder csv = new StringBuilder();

        // Header row — exactly as you want it
        csv.append("SourceIP,DestinationIP,Protocol,SourcePort,DestinationPort,PacketSize,Payload\n");

        for (Packet packet : packets) {

            csv.append(safe(packet.getSourceIp())).append(",");
            csv.append(safe(packet.getDestinationIp())).append(",");
            csv.append(safe(packet.getProtocol())).append(",");
            csv.append(formatPort(packet.getSourcePort())).append(",");
            csv.append(formatPort(packet.getDestinationPort())).append(",");
            csv.append(packet.getPacketSize()).append(",");
            csv.append(csvSafe(packet.getPayload())).append("\n");
        }

        return csv.toString();
    }

    private String formatPort(int port) {
        if (port <= 0) return "N/A";
        return String.valueOf(port);
    }

    private String safe(String value) {
        return value != null ? value : "N/A";
    }

    private String csvSafe(String s) {
        if (s == null || s.isBlank()) return "";
        String cleaned = s.replaceAll("[^\\x20-\\x7E]", "")
                .replace("\"", "\"\"")
                .replace("\n", " ")
                .trim();
        return "\"" + cleaned + "\"";
    }
}