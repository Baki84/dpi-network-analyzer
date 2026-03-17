package com.dpi.networkanalyzer.controller;

import com.dpi.networkanalyzer.service.PacketExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/packets")
@CrossOrigin(origins = "*")
public class PacketExportController {

    private final PacketExportService exportService;

    public PacketExportController(PacketExportService exportService) {
        this.exportService = exportService;
    }

    // GET http://localhost:8080/packets/export/csv
    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportPackets() {

        String csvData = exportService.exportPacketsToCSV();

        // Convert to bytes using UTF-8
        // This is what fixes the garbled characters in Excel
        // Excel needs the BOM (Byte Order Mark) at the start to
        // understand the file is UTF-8 encoded
        byte[] bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] csvBytes = csvData.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        // Combine BOM + CSV content
        byte[] result = new byte[bom.length + csvBytes.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(csvBytes, 0, result, bom.length, csvBytes.length);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=packets_export.csv")
                .header(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8")
                .body(result);
    }
}