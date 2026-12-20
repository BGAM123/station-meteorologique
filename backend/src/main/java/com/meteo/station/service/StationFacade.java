package com.meteo.station.service;

import com.meteo.station.dto.DashboardDto;
import com.meteo.station.dto.MeasurementDto;
import com.meteo.station.dto.SensorDto;
import com.meteo.station.repo.TerminalRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** FACADE - simple entry point for use cases that orchestrate several subsystems (admin console, export). */
@Service
public class StationFacade {
    private final SensorService sensors;
    private final MeasurementService measurements;
    private final ExportService exports;
    private final TerminalRepository terminals;

    public StationFacade(SensorService sensors, MeasurementService measurements,
                         ExportService exports, TerminalRepository terminals) {
        this.sensors = sensors;
        this.measurements = measurements;
        this.exports = exports;
        this.terminals = terminals;
    }

    public DashboardDto dashboard() {
        List<SensorDto> list = sensors.list();
        Map<String, Long> byHealth = list.stream()
                .collect(Collectors.groupingBy(SensorDto::health, TreeMap::new, Collectors.counting()));
        return new DashboardDto(list, measurements.latestPerSensor(), byHealth, terminals.countByActiveTrue());
    }

    public ExportService.ExportResult export(String format, Long sensorId, String parameter,
                                             Instant from, Instant to, int limit) {
        List<MeasurementDto> rows = measurements.history(sensorId, parameter, from, to, limit);
        return exports.export(format, rows);
    }
}
