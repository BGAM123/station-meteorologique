package edu.station.infrastructure;
import edu.station.application.port.*;
import edu.station.domain.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public class JpaMeasurementRepositoryAdapter implements MeasurementRepository {
 private final MeasurementJpaRepository jpa;
 public JpaMeasurementRepositoryAdapter(MeasurementJpaRepository jpa){this.jpa=jpa;}
 public Measurement save(Measurement m){jpa.save(new MeasurementEntity(m));return m;}
 public List<Measurement> latest(UUID sensorId,int limit){var rows=sensorId==null?jpa.findTop100ByOrderByMeasuredAtDesc():jpa.findTop100BySensorIdOrderByMeasuredAtDesc(sensorId);return rows.stream().limit(Math.min(limit,100)).map(this::domain).toList();}
 public long count(){return jpa.count();}
 public List<Measurement> search(MeasurementCriteria c){Pageable p=PageRequest.of(c.page(),c.size(),Sort.by(Sort.Direction.DESC,"measuredAt"));Page<MeasurementEntity> result;
  if(c.sensorId()!=null&&c.type()!=null&&c.from()!=null&&c.to()!=null)result=jpa.findBySensorIdAndTypeAndMeasuredAtBetween(c.sensorId(),c.type(),c.from(),c.to(),p);
  else if(c.sensorId()!=null)result=jpa.findBySensorId(c.sensorId(),p);else if(c.type()!=null)result=jpa.findByType(c.type(),p);else if(c.from()!=null&&c.to()!=null)result=jpa.findByMeasuredAtBetween(c.from(),c.to(),p);else result=jpa.findAll(p);
  return result.getContent().stream().map(this::domain).toList();
 }
 private Measurement domain(MeasurementEntity e){return new Measurement(e.id,e.sensorId,e.type,e.value,e.unit,e.measuredAt,e.receivedAt);}
}
