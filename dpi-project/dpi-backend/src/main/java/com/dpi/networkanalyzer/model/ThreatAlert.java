package com.dpi.networkanalyzer.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ThreatAlert{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)

    private UUID id;

    private String sourceIp;
    private String destinationIp;

    @Column(columnDefinition = "TEXT")
    private String threatMessage;

    private LocalDateTime detectedAt;
}
