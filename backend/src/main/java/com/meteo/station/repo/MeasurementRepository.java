package com.meteo.station.repo;

import com.meteo.station.domain.Measurement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MeasurementRepository extends JpaRepository<Measurement, Long>, JpaSpecificationExecutor<Measurement> {

    @Override
    @EntityGraph(attributePaths = {"sensor", "sensor.parameterType"})
    Page<Measurement> findAll(Specification<Measurement> spec, Pageable pageable);

    @Query("""
            select m from Measurement m join fetch m.sensor s join fetch s.parameterType
            where m.id in (select max(m2.id) from Measurement m2 group by m2.sensor.id)
            order by s.name
            """)
    List<Measurement> findLatestPerSensor();
}
