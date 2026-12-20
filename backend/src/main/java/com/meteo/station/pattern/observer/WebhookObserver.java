package com.meteo.station.pattern.observer;

import com.meteo.station.dto.MeasurementDto;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/** Concrete observer: pushes the measurement as JSON to the terminal's callback URL (mobile backend, third-party app...). */
public class WebhookObserver extends FilteredObserver {
    private final RestClient client;
    private final String url;

    public WebhookObserver(RestClient client, String url, String parameterCode) {
        super(parameterCode);
        this.client = client;
        this.url = url;
    }

    @Override
    public void update(MeasurementDto m) {
        client.post().uri(url).contentType(MediaType.APPLICATION_JSON).body(m).retrieve().toBodilessEntity();
    }

    @Override
    public void close() { /* nothing to release */ }
}
