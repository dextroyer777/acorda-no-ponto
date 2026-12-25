package br.com.acordaponto.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeofenceTest {

    @Test
    void containsItsCenter() {
        GeoPoint center = new GeoPoint(-23.5505, -46.6333);
        Geofence geofence = new Geofence("Destino", center, 100);

        assertTrue(geofence.contains(center));
    }

    @Test
    void excludesPositionsOutsideItsRadius() {
        Geofence geofence = new Geofence(
                "Destino",
                new GeoPoint(-23.5505, -46.6333),
                100);

        assertFalse(geofence.contains(new GeoPoint(-23.5605, -46.6333)));
    }

    @Test
    void rejectsInvalidCoordinates() {
        assertThrows(IllegalArgumentException.class, () -> new GeoPoint(91, 0));
    }

    @Test
    void includesTheEdgeOfTheRadius() {
        GeoPoint center = new GeoPoint(0, 0);
        GeoPoint edge = new GeoPoint(0.001, 0);
        double distance = center.distanceMetersTo(edge);

        assertTrue(new Geofence("Destino", center, distance).contains(edge));
        assertFalse(new Geofence("Destino", center, distance - 0.01).contains(edge));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void requiresAName(String name) {
        assertThrows(IllegalArgumentException.class, () -> new Geofence(name, new GeoPoint(0, 0), 100));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1, Double.NaN, Double.POSITIVE_INFINITY})
    void requiresAPositiveFiniteRadius(double radius) {
        assertThrows(IllegalArgumentException.class, () -> new Geofence("Destino", new GeoPoint(0, 0), radius));
    }

    @Test
    void requiresACenterAndAPosition() {
        assertThrows(NullPointerException.class, () -> new Geofence("Destino", null, 100));
        assertThrows(NullPointerException.class,
                () -> new Geofence("Destino", new GeoPoint(0, 0), 100).contains(null));
    }
}
