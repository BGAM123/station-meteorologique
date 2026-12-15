package edu.station.infrastructure;
import edu.station.application.port.*;
import edu.station.domain.*;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public class JpaSensorRepositoryAdapter implements SensorRepository {
 private final SensorJpaRepository jpa;
 public JpaSensorRepositoryAdapter(SensorJpaRepository jpa){this.jpa=jpa;}
 public Sensor save(Sensor s){return jpa.save(new SensorEntity(s)).toDomain();}
 public Optional<Sensor> findById(UUID id){return jpa.findById(id).map(SensorEntity::toDomain);}
 public Optional<Sensor> findById(UUID id){return jpa.findById(id).map(SensorEntity::toDomain);}
 public Optional<Sensor> findByReference(String ref){return jpa.findByReference(ref).map(SensorEntity::toDomain);}
 public List<Sensor> findAll(){return jpa.findAll().stream().map(SensorEntity::toDomain).toList();}
}



