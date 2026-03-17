package com.dpi.networkanalyzer.controller;

import com.dpi.networkanalyzer.dto.ParsedPacketDTO;
import com.dpi.networkanalyzer.model.Packet;
import com.dpi.networkanalyzer.service.PacketService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/packets")
@CrossOrigin(origins = "*")
public class PacketController {

    private final PacketService packetService;

    public PacketController(PacketService packetService) {
        this.packetService = packetService;
    }

    @PostMapping
    public Packet savePacket(@RequestBody Packet packet) {
        return packetService.save(packet);
    }

    @GetMapping
    public List<Packet> getAllPackets() {
        return packetService.getAllPackets();
    }

    @GetMapping("/parsed")
    public List<ParsedPacketDTO> getAllParsedPackets() {
        return packetService.getAllParsedPackets();
    }

    @GetMapping("/parsed/{id}")
    public ParsedPacketDTO getParsedPacket(@PathVariable UUID id) {
        return packetService.parseAndConvertPacket(id);
    }
    @GetMapping("/filter")
    public List<Packet> filterPackets(
            @RequestParam(required = false) String protocol,
            @RequestParam(required = false) String srcIp,
            @RequestParam(required = false) String dstIp,
            @RequestParam(required = false) Integer srcPort,
            @RequestParam(required = false) Integer dstPort,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return packetService.filterPackets(
                protocol, srcIp, dstIp, srcPort, dstPort, from, to
        );
    }
}