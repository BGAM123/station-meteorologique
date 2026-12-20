package com.meteo.station.pattern.observer;

import com.meteo.station.dto.MeasurementDto;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

/** Concrete observer: pushes to a browser/dashboard/display over a Server-Sent-Events stream. */
public class SseObserver extends FilteredObserver {
    private final SseEmitter emitter;

    public SseObserver(SseEmitter emitter, String parameterCode) {
        super(parameterCode);
        this.emitter = emitter;
    }

    @Override
    public synchronized void update(MeasurementDto m) throws IOException {
        emitter.send(SseEmitter.event().name("measurement").data(m));
    }

    @Override
    public void close() {
        try { emitter.complete(); } catch (Exception ignored) { }
    }
}
