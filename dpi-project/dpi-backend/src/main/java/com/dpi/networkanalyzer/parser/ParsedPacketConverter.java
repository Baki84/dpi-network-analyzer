package com.dpi.networkanalyzer.parser;

import com.dpi.networkanalyzer.dto.ParsedPacketDTO;

public class ParsedPacketConverter {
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