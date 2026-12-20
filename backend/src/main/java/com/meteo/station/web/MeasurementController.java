package com.meteo.station.web;

import com.meteo.station.dto.MeasurementDto;
import com.meteo.station.dto.MeasurementRequest;
import com.meteo.station.service.MeasurementService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/measurements")
public class MeasurementController {
    private final MeasurementService service;

    public MeasurementController(MeasurementService service) { this.service = service; }

    /** Entry point for real (PUSH) sensors and third-party acquisition gateways. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MeasurementDto ingest(@Valid @RequestBody MeasurementRequest r) { return service.record(r); }

    @GetMapping
    public List<MeasurementDto> history(
            @RequestParam(required = false) Long sensorId,
            @RequestParam(required = false) String parameter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "1000") int limit) {
        return service.history(sensorId, parameter, from, to, limit);
    }

    @GetMapping("/latest")
    public List<MeasurementDto> latest() { return service.latestPerSensor(); }
}
