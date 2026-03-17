package com.dpi.networkanalyzer.capture;

import com.dpi.networkanalyzer.model.Packet;
import com.dpi.networkanalyzer.service.PacketService;
import jakarta.annotation.PostConstruct;
import org.pcap4j.core.*;
import org.pcap4j.packet.*;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class PacketSnifferService {

    private static boolean started = false;
    private final PacketService packetService;
    private static final int MAX_PAYLOAD_LENGTH = 200; // max chars for DB

    public PacketSnifferService(PacketService packetService) {
        this.packetService = packetService;
    }

    @PostConstruct
    public void startSniffer() {
        if (started) return;
        started = true;

        new Thread(() -> {
            try {
                List<PcapNetworkInterface> interfaces = Pcaps.findAllDevs();
                if (interfaces == null || interfaces.isEmpty()) {
                    System.out.println("No network interfaces found.");
                    return;
                }

                System.out.println("Available Network Interfaces:");
                for (int i = 0; i < interfaces.size(); i++) {
                    System.out.println(i + " : " + interfaces.get(i).getName() + " - " + interfaces.get(i).getDescription());
                }

                PcapNetworkInterface nif = interfaces.get(4);
                System.out.println("Capturing packets from: " + nif.getName());

                int snapLen = 65536;
                PcapNetworkInterface.PromiscuousMode mode = PcapNetworkInterface.PromiscuousMode.PROMISCUOUS;
                int timeout = 10;

                PcapHandle handle = nif.openLive(snapLen, mode, timeout);

                PacketListener listener = packet -> {
                    try {
                        int packetSize = packet.length();
                        String protocol = "Other";
                        String sourceIp = "N/A";
                        String destinationIp = "N/A";
                        int srcPort = -1;
                        int dstPort = -1;
                        String application = "Unknown";
                        String payload = "";

                        // ---------- Protocol + Ports ----------
                        if (packet.contains(TcpPacket.class)) {
                            protocol = "TCP";
                            TcpPacket tcp = packet.get(TcpPacket.class);
                            srcPort = tcp.getHeader().getSrcPort().valueAsInt();
                            dstPort = tcp.getHeader().getDstPort().valueAsInt();
                            payload = safePayload(tcp.getPayload(), srcPort, dstPort);
                        } else if (packet.contains(UdpPacket.class)) {
                            protocol = "UDP";
                            UdpPacket udp = packet.get(UdpPacket.class);
                            srcPort = udp.getHeader().getSrcPort().valueAsInt();
                            dstPort = udp.getHeader().getDstPort().valueAsInt();
                            payload = safePayload(udp.getPayload(), srcPort, dstPort);
                        } else if (packet.contains(IcmpV4CommonPacket.class)) {
                            protocol = "ICMP";
                        } else if (packet.contains(ArpPacket.class)) {
                            protocol = "ARP";
                        }

                        // ---------- IP Extraction ----------
                        if (packet.contains(IpV4Packet.class)) {
                            IpV4Packet ipPacket = packet.get(IpV4Packet.class);
                            sourceIp = ipPacket.getHeader().getSrcAddr().getHostAddress();
                            destinationIp = ipPacket.getHeader().getDstAddr().getHostAddress();
                        } else if (packet.contains(IpV6Packet.class)) {
                            IpV6Packet ipPacket = packet.get(IpV6Packet.class);
                            sourceIp = ipPacket.getHeader().getSrcAddr().getHostAddress();
                            destinationIp = ipPacket.getHeader().getDstAddr().getHostAddress();
                        } else if (packet.contains(ArpPacket.class)) {
                            ArpPacket arp = packet.get(ArpPacket.class);
                            sourceIp = arp.getHeader().getSrcProtocolAddr().getHostAddress();
                            destinationIp = arp.getHeader().getDstProtocolAddr().getHostAddress();
                        }

                        // ---------- Application Detection ----------
                        if (srcPort == 80 || dstPort == 80) application = "HTTP";
                        else if (srcPort == 443 || dstPort == 443) application = "HTTPS";
                        else if (srcPort == 53 || dstPort == 53) application = "DNS";
                        else if (srcPort == 22 || dstPort == 22) application = "SSH";
                        else if (srcPort == 21 || dstPort == 21) application = "FTP";
                        else if (srcPort == 25 || dstPort == 25) application = "SMTP";

                        // ---------- DNS Packet Detection ----------
                        if (packet.contains(DnsPacket.class)) {
                            DnsPacket dns = packet.get(DnsPacket.class);
                            if (!dns.getHeader().getQuestions().isEmpty()) {
                                String domain = dns.getHeader().getQuestions().get(0).getQName().getName();
                                payload = "DNS Query: " + domain;
                                application = "DNS";
                                System.out.println("DNS Query Detected: " + domain);
                            }
                        }

                        // ---------- Debug Print ----------
                        System.out.println("------------------------------------------------");
                        System.out.println("Protocol: " + protocol);
                        System.out.println("Source IP: " + sourceIp);
                        System.out.println("Destination IP: " + destinationIp);
                        System.out.println("Source Port: " + srcPort);
                        System.out.println("Destination Port: " + dstPort);
                        System.out.println("Application: " + application);
                        System.out.println("Packet Size: " + packetSize + " bytes");
                        if (!payload.isEmpty()) System.out.println("Payload: " + payload);

                        // ---------- Save Packet to DB ----------
                        Packet dbPacket = new Packet();
                        dbPacket.setProtocol(protocol);
                        dbPacket.setSourceIp(sourceIp);
                        dbPacket.setDestinationIp(destinationIp);
                        dbPacket.setPacketSize(packetSize);
                        dbPacket.setPayload(payload);
                        dbPacket.setSourcePort(srcPort);
                        dbPacket.setDestinationPort(dstPort);
                        packetService.saveAndParse(dbPacket);

                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                };

                handle.loop(-1, listener);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    // ---------- Helper Method ----------
    private String safePayload(org.pcap4j.packet.Packet payloadPacket, int srcPort, int dstPort) {
        if (payloadPacket == null) return "";

        // Skip storing payload for HTTPS traffic
        if (srcPort == 443 || dstPort == 443) return "Encrypted payload";

        byte[] data = payloadPacket.getRawData();
        if (data.length == 0) return "";

        // Convert to readable UTF-8 safely
        String str = new String(data, StandardCharsets.UTF_8);
        boolean hasNonPrintable = str.chars().anyMatch(c -> c < 32 || c > 126);
        if (hasNonPrintable) {
            // Convert to hex string if binary data
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < Math.min(data.length, MAX_PAYLOAD_LENGTH / 2); i++) {
                hex.append(String.format("%02X", data[i]));
            }
            if (data.length > MAX_PAYLOAD_LENGTH / 2) hex.append("...");
            return hex.toString();
        } else {
            return str.length() > MAX_PAYLOAD_LENGTH ? str.substring(0, MAX_PAYLOAD_LENGTH) + "..." : str;
        }
    }
}