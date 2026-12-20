package com.meteo.station.pattern.strategy;

import com.meteo.station.dto.MeasurementDto;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class CsvExportStrategy implements ExportStrategy {
    @Override public String format() { return "csv"; }
    @Override public String contentType() { return "text/csv; charset=UTF-8"; }
    @Override public String extension() { return "csv"; }

    @Override
    public void export(List<MeasurementDto> rows, OutputStream out) throws IOException {
        StringBuilder sb = new StringBuilder("id,sensor_id,sensor_name,parameter,unit,value,measured_at,latitude,longitude\n");
        for (MeasurementDto m : rows) {
            sb.append(m.id()).append(',').append(m.sensorId()).append(',').append(esc(m.sensorName())).append(',')
              .append(m.parameter()).append(',').append(esc(m.unit())).append(',').append(m.value()).append(',')
              .append(m.measuredAt()).append(',').append(m.latitude()).append(',').append(m.longitude()).append('\n');
        }
        out.write(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String esc(String s) {
        if (s == null) return "";
        return (s.contains(",") || s.contains("\"") || s.contains("\n")) ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }
}
