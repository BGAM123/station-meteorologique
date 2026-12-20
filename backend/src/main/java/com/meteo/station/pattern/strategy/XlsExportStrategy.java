package com.meteo.station.pattern.strategy;

import com.meteo.station.dto.MeasurementDto;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

@Component
public class XlsExportStrategy implements ExportStrategy {
    private static final String[] HEADERS =
            {"id", "sensor_id", "sensor_name", "parameter", "unit", "value", "measured_at", "latitude", "longitude"};

    @Override public String format() { return "xls"; }
    @Override public String contentType() { return "application/vnd.ms-excel"; }
    @Override public String extension() { return "xls"; }

    @Override
    public void export(List<MeasurementDto> rows, OutputStream out) throws IOException {
        try (HSSFWorkbook wb = new HSSFWorkbook()) {
            Sheet sheet = wb.createSheet("measurements");
            Row h = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) h.createCell(i).setCellValue(HEADERS[i]);
            int r = 1;
            for (MeasurementDto m : rows) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(m.id());
                row.createCell(1).setCellValue(m.sensorId());
                row.createCell(2).setCellValue(m.sensorName());
                row.createCell(3).setCellValue(m.parameter());
                row.createCell(4).setCellValue(m.unit());
                row.createCell(5).setCellValue(m.value());
                row.createCell(6).setCellValue(m.measuredAt().toString());
                row.createCell(7).setCellValue(m.latitude());
                row.createCell(8).setCellValue(m.longitude());
            }
            wb.write(out);
        }
    }
}
