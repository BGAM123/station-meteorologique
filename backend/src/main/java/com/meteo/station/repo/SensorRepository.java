package com.meteo.station.repo;

import com.meteo.station.domain.Sensor;
import com.meteo.station.domain.SensorMode;
import com.meteo.station.domain.SensorStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SensorRepository extends JpaRepository<Sensor, Long> {

    @Query("select s from Sensor s join fetch s.parameterType order by s.id")
    List<Sensor> findAllWithType();

    @Query("select s from Sensor s join fetch s.parameterType where s.status = :status and s.mode = :mode")
    List<Sensor> findByStatusAndMode(@Param("status") SensorStatus status, @Param("mode") SensorMode mode);

    /** PostGIS: sensors within :radius metres of a point (geography cast = real metres). */
    @Query(value = """
            SELECT s.* FROM sensor s
            WHERE ST_DWithin(CAST(s.location AS geography),
                             CAST(ST_SetSRID(ST_MakePoint(:lon, :lat), 4326) AS geography),
                             :radius)
            """, nativeQuery = true)
    List<Sensor> findNearby(@Param("lat") double lat, @Param("lon") double lon, @Param("radius") double radius);
}
