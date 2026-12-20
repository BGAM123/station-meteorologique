package com.meteo.station.service;

import com.meteo.station.domain.Sensor;
import com.meteo.station.dto.SensorDto;
import com.meteo.station.dto.SensorRequest;
import com.meteo.station.domain.SensorStatus;
import com.meteo.station.pattern.factory.SensorFactory;
import com.meteo.station.repo.SensorRepository;
import com.meteo.station.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SensorService {
    private final SensorRepository repo;
    private final ParameterTypeService parameters;
    private final SensorFactory factory;

    public SensorService(SensorRepository repo, ParameterTypeService parameters, SensorFactory factory) {
        this.repo = repo;
        this.parameters = parameters;
        this.factory = factory;
    }

    @Transactional
    public SensorDto create(SensorRequest r) {
        Sensor s = factory.create(r, parameters.getByCode(r.parameterCode()));
        return SensorDto.from(repo.save(s));
    }

    @Transactional(readOnly = true)
    public List<SensorDto> list() {
        return repo.findAllWithType().stream().map(SensorDto::from).toList();
    }

    @Transactional(readOnly = true)
    public SensorDto get(Long id) {
        return SensorDto.from(find(id));
    }

    @Transactional
    public SensorDto setStatus(Long id, SensorStatus status) {
        Sensor s = find(id);
        s.setStatus(status);
        return SensorDto.from(s);
    }

    @Transactional(readOnly = true)
    public List<SensorDto> nearby(double lat, double lon, double radiusMeters) {
        return repo.findNearby(lat, lon, radiusMeters).stream().map(SensorDto::from).toList();
    }

    /** GeoJSON FeatureCollection for the admin map. */
    @Transactional(readOnly = true)
    public Map<String, Object> geoJson() {
        List<Map<String, Object>> features = new ArrayList<>();
        for (SensorDto s : list()) {
            Map<String, Object> geometry = new LinkedHashMap<>();
            geometry.put("type", "Point");
            geometry.put("coordinates", List.of(s.longitude(), s.latitude()));
            Map<String, Object> f = new LinkedHashMap<>();
            f.put("type", "Feature");
            f.put("geometry", geometry);
            f.put("properties", s);
            features.add(f);
        }
        Map<String, Object> fc = new LinkedHashMap<>();
        fc.put("type", "FeatureCollection");
        fc.put("features", features);
        return fc;
    }

    private Sensor find(Long id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("Sensor " + id));
    }
}
