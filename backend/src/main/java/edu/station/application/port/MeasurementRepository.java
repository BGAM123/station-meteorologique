package edu.station.application.port;
import edu.station.domain.Measurement;
import java.util.*;
public interface MeasurementRepository { Measurement save(Measurement measurement); List<Measurement> latest(UUID sensorId,int limit); List<Measurement> search(MeasurementCriteria criteria); long count();void deleteBySensorId(UUID sensorId); }
