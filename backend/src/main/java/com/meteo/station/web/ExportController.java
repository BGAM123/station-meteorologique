package com.meteo.station.web;

import com.meteo.station.service.ExportService.ExportResult;
import com.meteo.station.service.StationFacade;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/export")
public class ExportController {
    private final StationFacade facade;

    public ExportController(StationFacade facade) { this.facade = facade; }

    /** /api/export?format=csv|xls|json&parameter=TEMPERATURE&from=2026-12-16T00:00:00Z */
    @GetMapping
    public ResponseEntity<byte[]> export(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Long sensorId,
            @RequestParam(required = false) String parameter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "50000") int limit) {
        ExportResult r = facade.export(format, sensorId, parameter, from, to, limit);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(r.filename()).build().toString())
                .contentType(MediaType.parseMediaType(r.contentType()))
                .body(r.content());
    }
}
