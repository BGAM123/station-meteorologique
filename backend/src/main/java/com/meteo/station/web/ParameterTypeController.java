package com.meteo.station.web;

import com.meteo.station.dto.ParameterTypeDto;
import com.meteo.station.dto.ParameterTypeRequest;
import com.meteo.station.service.ParameterTypeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parameters")
public class ParameterTypeController {
    private final ParameterTypeService service;

    public ParameterTypeController(ParameterTypeService service) { this.service = service; }

    @GetMapping
    public List<ParameterTypeDto> list() { return service.list(); }

    /** Add a brand-new measurable parameter (e.g. WIND_SPEED) without redeploying. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParameterTypeDto create(@Valid @RequestBody ParameterTypeRequest r) { return service.create(r); }
}
