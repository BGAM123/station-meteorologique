package com.meteo.station.dto;

import com.meteo.station.domain.TerminalType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TerminalRequest(@NotBlank String name, @NotNull TerminalType type,
                              String callbackUrl, String parameterCode) {}
