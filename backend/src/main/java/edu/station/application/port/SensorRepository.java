package edu.station.application.port;
import edu.station.domain.Sensor; import java.util.*;
public interface SensorRepository {Sensor save(Sensor sensor);Optional<Sensor> findById(UUID id);Optional<Sensor> findByReference(String reference);List<Sensor> findAll();void delete(UUID id);}
