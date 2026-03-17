package com.dpi.networkanalyzer.controller;


import com.dpi.networkanalyzer.model.ThreatAlert;
import com.dpi.networkanalyzer.repository.ThreatAlertRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/alerts")
public class ThreatAlertController {
    private final ThreatAlertRepository alertRepository;

    public ThreatAlertController(ThreatAlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @GetMapping
    public List<ThreatAlert> getAllAlerts() {
        return alertRepository.findAll();
    }
}
