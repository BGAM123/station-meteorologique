package com.meteo.station.service;

import com.meteo.station.domain.Terminal;
import com.meteo.station.domain.TerminalType;
import com.meteo.station.dto.TerminalDto;
import com.meteo.station.dto.TerminalRequest;
import com.meteo.station.pattern.factory.ObserverFactory;
import com.meteo.station.pattern.observer.MeasurementSubject;
import com.meteo.station.pattern.observer.SseObserver;
import com.meteo.station.repo.TerminalRepository;
import com.meteo.station.web.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.net.URI;
import java.util.List;

/** Registration of terminals = subscription to the Subject. */
@Service
public class TerminalService {
    private static final Logger log = LoggerFactory.getLogger(TerminalService.class);

    private final TerminalRepository repo;
    private final MeasurementSubject subject;
    private final ObserverFactory factory;

    public TerminalService(TerminalRepository repo, MeasurementSubject subject, ObserverFactory factory) {
        this.repo = repo;
        this.subject = subject;
        this.factory = factory;
    }

    @Transactional
    public TerminalDto register(TerminalRequest r) {
        if (r.type() == TerminalType.WEBHOOK) validateUrl(r.callbackUrl());
        Terminal t = new Terminal();
        t.setName(r.name());
        t.setType(r.type());
        t.setCallbackUrl(r.type() == TerminalType.WEBHOOK ? r.callbackUrl() : null);
        t.setParameterCode(r.parameterCode() == null || r.parameterCode().isBlank() ? null : r.parameterCode().trim().toUpperCase());
        t = repo.save(t);
        if (t.getType() == TerminalType.WEBHOOK) subject.attach(t.getId(), factory.webhook(t));
        return TerminalDto.from(t);
    }

    @Transactional(readOnly = true)
    public List<TerminalDto> list() {
        return repo.findAll().stream().map(TerminalDto::from).toList();
    }

    @Transactional
    public void unregister(Long id) {
        Terminal t = repo.findById(id).orElseThrow(() -> ApiException.notFound("Terminal " + id));
        t.setActive(false);
        subject.detach(id);
    }

    /** Opens the SSE stream of a registered SSE terminal and subscribes it. */
    @Transactional(readOnly = true)
    public SseEmitter openStream(Long id) {
        Terminal t = repo.findById(id).filter(Terminal::isActive)
                .orElseThrow(() -> ApiException.notFound("Active terminal " + id));
        if (t.getType() != TerminalType.SSE) throw ApiException.badRequest("Terminal " + id + " is not an SSE terminal");

        SseEmitter emitter = new SseEmitter(0L); // no timeout
        SseObserver observer = factory.sse(t, emitter);
        Runnable cleanup = () -> subject.detach(id, observer);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(e -> cleanup.run());
        subject.attach(id, observer);
        try {
            emitter.send(SseEmitter.event().name("connected").data("terminal " + id));
        } catch (IOException e) {
            cleanup.run();
        }
        return emitter;
    }

    /** After a restart, webhook subscribers are re-attached from the database. */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional(readOnly = true)
    public void reattachWebhooks() {
        repo.findByActiveTrueAndType(TerminalType.WEBHOOK)
                .forEach(t -> subject.attach(t.getId(), factory.webhook(t)));
        log.info("{} webhook terminal(s) re-attached", subject.size());
    }

    private static void validateUrl(String url) {
        try {
            URI u = URI.create(url == null ? "" : url);
            if (u.getHost() == null || !("http".equals(u.getScheme()) || "https".equals(u.getScheme()))) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("callbackUrl must be a valid http(s) URL for WEBHOOK terminals");
        }
    }
}
