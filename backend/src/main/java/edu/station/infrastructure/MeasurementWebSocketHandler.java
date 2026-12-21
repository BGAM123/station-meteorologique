package edu.station.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.station.domain.Measurement;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MeasurementWebSocketHandler extends TextWebSocketHandler {
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final ObjectMapper mapper;

    public MeasurementWebSocketHandler(ObjectMapper mapper) { this.mapper = mapper; }

    @Override public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(new ConcurrentWebSocketSessionDecorator(session, 10_000, 512_000));
    }

    @Override public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.removeIf(s -> s.getId().equals(session.getId()));
    }

    public void broadcast(Measurement measurement) {
        final TextMessage message;
        try { message = new TextMessage(mapper.writeValueAsString(measurement)); }
        catch (IOException exception) { return; }
        sessions.removeIf(session -> {
            if (!session.isOpen()) return true;
            try { session.sendMessage(message); return false; }
            catch (IOException exception) { try { session.close(CloseStatus.SERVER_ERROR); } catch (IOException ignored) { }
                return true; }
        });
    }
}
