package com.meteo.station.web;

import com.meteo.station.dto.SensorDto;
import com.meteo.station.dto.SensorRequest;
import com.meteo.station.dto.StatusRequest;
import com.meteo.station.service.SensorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sensors")
public class SensorController {
    private final SensorService service;

    public SensorController(SensorService service) { this.service = service; }

    @GetMapping
    public List<SensorDto> list() { return service.list(); }

    @GetMapping("/{id}")
    public SensorDto get(@PathVariable Long id) { return service.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SensorDto create(@Valid @RequestBody SensorRequest r) { return service.create(r); }

    @PatchMapping("/{id}/status")
    public SensorDto setStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        return service.setStatus(id, r.status());
    }

    /** PostGIS proximity search, e.g. /api/sensors/nearby?lat=3.848&lon=11.502&radius=5000 */
    @GetMapping("/nearby")
    public List<SensorDto> nearby(@RequestParam double lat, @RequestParam double lon,
                                  @RequestParam(defaultValue = "5000") double radius) {
        return service.nearby(lat, lon, radius);
    }

    @GetMapping("/geojson")
    public Map<String, Object> geoJson() { return service.geoJson(); }
}
