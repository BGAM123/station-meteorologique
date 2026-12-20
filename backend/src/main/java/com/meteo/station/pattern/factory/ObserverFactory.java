package com.meteo.station.pattern.factory;

import com.meteo.station.domain.Terminal;
import com.meteo.station.pattern.observer.MeasurementObserver;
import com.meteo.station.pattern.observer.SseObserver;
import com.meteo.station.pattern.observer.WebhookObserver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** FACTORY - builds the right observer for each kind of terminal. New terminal kinds = new method/branch here only. */
@Component
public class ObserverFactory {
    private final RestClient restClient;

    public ObserverFactory(RestClient.Builder builder, @Value("${station.webhook.timeout-ms:3000}") int timeoutMs) {
        SimpleClientHttpRequestFactory rf = new SimpleClientHttpRequestFactory();
        rf.setConnectTimeout(timeoutMs);
        rf.setReadTimeout(timeoutMs);
        this.restClient = builder.requestFactory(rf).build();
    }

    public MeasurementObserver webhook(Terminal t) {
        return new WebhookObserver(restClient, t.getCallbackUrl(), t.getParameterCode());
    }

    public SseObserver sse(Terminal t, SseEmitter emitter) {
        return new SseObserver(emitter, t.getParameterCode());
    }
}
