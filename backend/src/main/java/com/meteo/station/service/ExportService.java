package com.meteo.station.service;

import com.meteo.station.dto.MeasurementDto;
import com.meteo.station.pattern.strategy.ExportStrategy;
import com.meteo.station.web.ApiException;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** STRATEGY context: picks the strategy from the requested format. Spring injects every ExportStrategy bean. */
@Service
public class ExportService {
    public record ExportResult(byte[] content, String contentType, String filename) {}

    private final Map<String, ExportStrategy> strategies;

    public ExportService(List<ExportStrategy> list) {
        this.strategies = list.stream().collect(Collectors.toMap(s -> s.format().toLowerCase(), Function.identity()));
    }

    public ExportResult export(String format, List<MeasurementDto> rows) {
        ExportStrategy s = strategies.get(format == null ? "" : format.toLowerCase());
        if (s == null) {
            throw ApiException.badRequest("Unsupported format '" + format + "'. Available: " + strategies.keySet());
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            s.export(rows, out);
            return new ExportResult(out.toByteArray(), s.contentType(), "measurements-" + LocalDate.now() + "." + s.extension());
        } catch (IOException e) {
            throw new IllegalStateException("Export failed", e);
        }
    }
}
