package com.dpi.networkanalyzer.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
public class Packet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String sourceIp;
    private String destinationIp;
    private String protocol;
    private int packetSize;

    @Column(name = "source_port")
    private int sourcePort = -1;

    @Column(name = "destination_port")
    private int destinationPort = -1;
    @Column(columnDefinition = "TEXT")
    private String payload;

    private LocalDateTime capturedAt;

    @PrePersist
    public void prePersist() {
        if (capturedAt == null) {
            capturedAt = LocalDateTime.now();
        }
    }
    @JsonIgnore
    @Transient // tells JPA to ignore this field
    private byte[] rawData;

    public byte[] getRawData() {
        if (payload == null) return new byte[0];
        return payload.getBytes(StandardCharsets.UTF_8);
    }

}