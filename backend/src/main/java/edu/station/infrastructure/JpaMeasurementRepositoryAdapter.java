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
 public void deleteBySensorId(UUID id){jpa.deleteBySensorId(id);}
 public List<Measurement> search(MeasurementCriteria c){Pageable p=PageRequest.of(c.page(),c.size(),Sort.by(Sort.Direction.DESC,"measuredAt"));
  org.springframework.data.jpa.domain.Specification<MeasurementEntity> spec=(root,query,cb)->cb.conjunction();
  if(c.sensorId()!=null)spec=spec.and((root,query,cb)->cb.equal(root.get("sensorId"),c.sensorId()));
  if(c.type()!=null)spec=spec.and((root,query,cb)->cb.equal(root.get("type"),c.type()));
  if(c.from()!=null)spec=spec.and((root,query,cb)->cb.greaterThanOrEqualTo(root.get("measuredAt"),c.from()));
  if(c.to()!=null)spec=spec.and((root,query,cb)->cb.lessThanOrEqualTo(root.get("measuredAt"),c.to()));
  return jpa.findAll(spec,p).getContent().stream().map(this::domain).toList();
 }
 private Measurement domain(MeasurementEntity e){return new Measurement(e.id,e.sensorId,e.type,e.value,e.unit,e.measuredAt,e.receivedAt);}
}
