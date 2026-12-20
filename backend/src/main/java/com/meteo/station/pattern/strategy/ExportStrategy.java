package com.meteo.station.pattern.strategy;

import com.meteo.station.dto.MeasurementDto;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/** STRATEGY - interchangeable export format, chosen at runtime by the user. New format = new @Component. */
public interface ExportStrategy {
    String format();
    String contentType();
    String extension();
    void export(List<MeasurementDto> rows, OutputStream out) throws IOException;
}
