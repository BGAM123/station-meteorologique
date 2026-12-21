package edu.station.infrastructure;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.stereotype.Component;
import edu.station.domain.Measurement;
@Component
public class MeasurementEventListener {
 private final MeasurementWebSocketHandler webSocket;
 public MeasurementEventListener(MeasurementWebSocketHandler webSocket){this.webSocket=webSocket;}
 @TransactionalEventListener public void afterCommit(Measurement measurement) { webSocket.broadcast(measurement); }
}
