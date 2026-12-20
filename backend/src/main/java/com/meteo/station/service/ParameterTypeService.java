package com.meteo.station.service;

import com.meteo.station.domain.ParameterType;
import com.meteo.station.dto.ParameterTypeDto;
import com.meteo.station.dto.ParameterTypeRequest;
import com.meteo.station.repo.ParameterTypeRepository;
import com.meteo.station.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ParameterTypeService {
    private final ParameterTypeRepository repo;

    public ParameterTypeService(ParameterTypeRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<ParameterTypeDto> list() {
        return repo.findAll().stream().map(ParameterTypeDto::from).toList();
    }

    @Transactional
    public ParameterTypeDto create(ParameterTypeRequest r) {
        String code = r.code().trim().toUpperCase();
        if (repo.findByCode(code).isPresent()) throw ApiException.conflict("Parameter " + code + " already exists");
        if (r.minValue() >= r.maxValue()) throw ApiException.badRequest("minValue must be lower than maxValue");
        ParameterType t = new ParameterType();
        t.setCode(code);
        t.setLabel(r.label());
        t.setUnit(r.unit());
        t.setMinValue(r.minValue());
        t.setMaxValue(r.maxValue());
        t.setNominalValue(r.nominalValue());
        return ParameterTypeDto.from(repo.save(t));
    }

    @Transactional(readOnly = true)
    public ParameterType getByCode(String code) {
        return repo.findByCode(code.trim().toUpperCase()).orElseThrow(() -> ApiException.notFound("Parameter " + code));
    }
}
