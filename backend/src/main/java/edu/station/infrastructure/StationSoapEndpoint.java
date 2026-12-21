package edu.station.infrastructure;

import edu.station.application.StationFacade;
import edu.station.domain.Measurement;
import org.springframework.stereotype.Component;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilderFactory;
import java.util.UUID;

@Endpoint
@Component
public class StationSoapEndpoint {
    private static final String NS = "urn:edu.station:weather:v1";
    private final StationFacade station;
    public StationSoapEndpoint(StationFacade station) { this.station = station; }

    @PayloadRoot(namespace = NS, localPart = "GetMeasurementsRequest")
    @ResponsePayload public Element getMeasurements(@RequestPayload Element request) {
        String id = request.getElementsByTagNameNS(NS, "sensorId").getLength() == 0 ? null
                : request.getElementsByTagNameNS(NS, "sensorId").item(0).getTextContent().trim();
        var rows = station.history(id == null || id.isBlank() ? null : UUID.fromString(id), null, null, null, 0, 100);
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element root = doc.createElementNS(NS, "GetMeasurementsResponse"); doc.appendChild(root);
            for (Measurement m : rows) {
                Element item = doc.createElementNS(NS, "measurement"); root.appendChild(item);
                add(doc,item,"id",m.id().toString()); add(doc,item,"sensorId",m.sensorId().toString());
                add(doc,item,"type",m.type().name()); add(doc,item,"value",Double.toString(m.value()));
                add(doc,item,"unit",m.unit()); add(doc,item,"measuredAt",m.measuredAt().toString());
            }
            return root;
        } catch (Exception e) { throw new IllegalStateException("Impossible de construire la réponse SOAP", e); }
    }
    private void add(Document doc, Element parent, String name, String value) {
        Element child=doc.createElementNS(NS,name);child.setTextContent(value);parent.appendChild(child);
    }
}
