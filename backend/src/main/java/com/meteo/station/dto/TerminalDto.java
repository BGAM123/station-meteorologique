package com.meteo.station.dto;

import com.meteo.station.domain.Terminal;
import com.meteo.station.domain.TerminalType;

import java.time.Instant;

public record TerminalDto(Long id, String name, TerminalType type, String callbackUrl,
                          String parameterCode, boolean active, Instant registeredAt) {
    public static TerminalDto from(Terminal t) {
        return new TerminalDto(t.getId(), t.getName(), t.getType(), t.getCallbackUrl(),
                t.getParameterCode(), t.isActive(), t.getRegisteredAt());
    }
}
