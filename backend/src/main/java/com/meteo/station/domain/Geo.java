package com.meteo.station.domain;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;

public final class Geo {
    public static final int SRID = 4326; // WGS84
    private static final GeometryFactory GF = new GeometryFactory(new PrecisionModel(), SRID);

    private Geo() {}

    public static Point point(double latitude, double longitude) {
        return GF.createPoint(new Coordinate(longitude, latitude)); // x = lon, y = lat
    }
}
