package com.meteo.station.pattern.strategy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meteo.station.dto.MeasurementDto;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

@Component
public class JsonExportStrategy implements ExportStrategy {
    private final ObjectMapper mapper;

    public JsonExportStrategy(ObjectMapper mapper) { this.mapper = mapper; }

    @Override public String format() { return "json"; }
    @Override public String contentType() { return "application/json"; }
    @Override public String extension() { return "json"; }

    @Override
    public void export(List<MeasurementDto> rows, OutputStream out) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(out, rows);
    }
}
