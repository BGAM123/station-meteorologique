package com.meteo.station.web;

import com.meteo.station.dto.TerminalDto;
import com.meteo.station.dto.TerminalRequest;
import com.meteo.station.service.TerminalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/terminals")
public class TerminalController {
    private final TerminalService service;

    public TerminalController(TerminalService service) { this.service = service; }

    /** A device registers itself with the station to be notified of every new measurement. */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public TerminalDto register(@Valid @RequestBody TerminalRequest r) { return service.register(r); }

    @GetMapping
    public List<TerminalDto> list() { return service.list(); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unregister(@PathVariable Long id) { service.unregister(id); }

    @GetMapping(value = "/{id}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@PathVariable Long id) { return service.openStream(id); }
}
