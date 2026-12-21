package edu.station.infrastructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
import edu.station.domain.SensorType;
import java.time.Instant;
import java.util.*;
interface MeasurementJpaRepository extends JpaRepository<MeasurementEntity,UUID>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<MeasurementEntity> {
 List<MeasurementEntity> findTop100ByOrderByMeasuredAtDesc(); List<MeasurementEntity> findTop100BySensorIdOrderByMeasuredAtDesc(UUID id);
 Page<MeasurementEntity> findBySensorIdAndTypeAndMeasuredAtBetween(UUID id,SensorType type,Instant from,Instant to,Pageable p);
 Page<MeasurementEntity> findBySensorId(UUID id,Pageable p); Page<MeasurementEntity> findByType(SensorType type,Pageable p); Page<MeasurementEntity> findByMeasuredAtBetween(Instant from,Instant to,Pageable p);
 void deleteBySensorId(UUID id);
}
