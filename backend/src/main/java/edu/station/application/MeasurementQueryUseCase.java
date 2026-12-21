package edu.station.application;
import edu.station.application.port.*;
import edu.station.domain.*;
import org.springframework.stereotype.Component;
import java.util.*;
@Component
public class MeasurementQueryUseCase {
 private final MeasurementRepository repository;
 public MeasurementQueryUseCase(MeasurementRepository repository){this.repository=repository;}
 public List<Measurement> search(MeasurementCriteria criteria){return repository.search(criteria);}
 public List<Measurement> latest(UUID sensorId){return repository.latest(sensorId,100);}
 public long count(){return repository.count();}
}
