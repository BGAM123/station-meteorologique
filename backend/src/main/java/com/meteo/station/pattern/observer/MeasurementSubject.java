package com.meteo.station.pattern.observer;

import com.meteo.station.dto.MeasurementDto;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * OBSERVER (GoF) - the Subject. Also a SINGLETON (one Spring bean).
 * Notifications are dispatched on a pool so a slow terminal never blocks ingestion.
 */
@Component
public class MeasurementSubject {
    private static final Logger log = LoggerFactory.getLogger(MeasurementSubject.class);

    private final Map<Long, MeasurementObserver> observers = new ConcurrentHashMap<>();
    private final Map<Long, AtomicInteger> failures = new ConcurrentHashMap<>();
    private final ExecutorService pool = Executors.newFixedThreadPool(8);
    private final int maxFailures;

    public MeasurementSubject(@Value("${station.webhook.max-failures:5}") int maxFailures) {
        this.maxFailures = maxFailures;
    }

    public void attach(long terminalId, MeasurementObserver observer) {
        MeasurementObserver old = observers.put(terminalId, observer);
        failures.remove(terminalId);
        if (old != null) old.close();
    }

    /** Unregister and close whatever observer is attached. */
    public void detach(long terminalId) {
        MeasurementObserver o = observers.remove(terminalId);
        failures.remove(terminalId);
        if (o != null) o.close();
    }

    /** Detach only if that exact observer is still the registered one (avoids killing a newer connection). */
    public void detach(long terminalId, MeasurementObserver expected) {
        if (observers.remove(terminalId, expected)) {
            failures.remove(terminalId);
            expected.close();
        }
    }

    public int size() { return observers.size(); }

    public void notifyObservers(MeasurementDto m) {
        observers.forEach((id, observer) -> {
            if (!observer.accepts(m)) return;
            pool.submit(() -> deliver(id, observer, m));
        });
    }

    private void deliver(long id, MeasurementObserver observer, MeasurementDto m) {
        try {
            observer.update(m);
            failures.remove(id);
        } catch (Exception e) {
            int n = failures.computeIfAbsent(id, k -> new AtomicInteger()).incrementAndGet();
            log.warn("Notification of terminal {} failed ({}/{}): {}", id, n, maxFailures, e.getMessage());
            if (n >= maxFailures) {
                log.warn("Terminal {} detached after {} consecutive failures", id, n);
                detach(id, observer);
            }
        }
    }

    @PreDestroy
    void shutdown() {
        observers.values().forEach(MeasurementObserver::close);
        pool.shutdown();
    }
}
