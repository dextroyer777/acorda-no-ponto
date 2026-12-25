package br.com.acordaponto.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GeoPointTest {

    private static final GeoPoint PAULISTA = new GeoPoint(-23.561414, -46.655881);

    @ParameterizedTest
    @CsvSource({"-90, -180", "90, 180", "0, 0"})
    void acceptsCoordinatesUpToTheLimits(double latitude, double longitude) {
        GeoPoint point = new GeoPoint(latitude, longitude);

        assertEquals(latitude, point.latitude());
        assertEquals(longitude, point.longitude());
    }

    @ParameterizedTest
    @ValueSource(doubles = {-90.0001, 90.0001, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void rejectsInvalidLatitude(double latitude) {
        assertThrows(IllegalArgumentException.class, () -> new GeoPoint(latitude, 0));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-180.0001, 180.0001, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void rejectsInvalidLongitude(double longitude) {
        assertThrows(IllegalArgumentException.class, () -> new GeoPoint(0, longitude));
    }

    @Test
    void distanceToItselfIsZero() {
        assertEquals(0, PAULISTA.distanceMetersTo(PAULISTA));
    }

    @Test
    void measuresOneDegreeOfLatitude() {
        // 1 grau de meridiano = raio da Terra * pi / 180
        assertEquals(111_194.9, new GeoPoint(0, 0).distanceMetersTo(new GeoPoint(1, 0)), 0.1);
    }

    @Test
    void degreeOfLongitudeShrinksAwayFromTheEquator() {
        double atEquator = new GeoPoint(0, 0).distanceMetersTo(new GeoPoint(0, 1));
        double atSixtyDegrees = new GeoPoint(60, 0).distanceMetersTo(new GeoPoint(60, 1));

        assertEquals(atEquator / 2, atSixtyDegrees, 5);
    }

    @Test
    void distanceIsTheSameInBothDirections() {
        GeoPoint rio = new GeoPoint(-22.9068, -43.1729);

        assertEquals(PAULISTA.distanceMetersTo(rio), rio.distanceMetersTo(PAULISTA), 1e-6);
    }

    @Test
    void takesTheShortWayAcrossTheDateLine() {
        double distance = new GeoPoint(0, 179.9995).distanceMetersTo(new GeoPoint(0, -179.9995));

        assertEquals(111.2, distance, 0.1);
    }

    @Test
    void measuresAntipodesWithoutLosingPrecision() {
        assertEquals(Math.PI * 6_371_000, new GeoPoint(0, 0).distanceMetersTo(new GeoPoint(0, 180)), 1);
    }

    @Test
    void requiresATarget() {
        assertThrows(NullPointerException.class, () -> PAULISTA.distanceMetersTo(null));
    }
}
