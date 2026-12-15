package edu.station.infrastructure;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SensorJpaRepository extends JpaRepository<SensorEntity,UUID> { Optional<SensorEntity> findByReference(String reference); }
