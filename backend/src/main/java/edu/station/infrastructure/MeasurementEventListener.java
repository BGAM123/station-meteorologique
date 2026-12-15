package edu.station.infrastructure;
import edu.station.application.*;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.stereotype.Component;
import edu.station.domain.Measurement;
@Component
public class MeasurementEventListener {
 @TransactionalEventListener public void afterCommit(Measurement measurement) { /* Abonné WebSocket ajouté dans l'incrément temps réel. */ }
}
