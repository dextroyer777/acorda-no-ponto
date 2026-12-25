package br.com.acordaponto.domain.model;

import org.junit.jupiter.api.Test;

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
}
