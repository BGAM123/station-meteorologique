package com.meteo.station.repo;

import com.meteo.station.domain.ParameterType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParameterTypeRepository extends JpaRepository<ParameterType, Long> {
    Optional<ParameterType> findByCode(String code);
}
