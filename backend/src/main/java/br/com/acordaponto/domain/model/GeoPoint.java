package br.com.acordaponto.domain.model;

import java.util.Objects;

public record GeoPoint(double latitude, double longitude) {

    private static final double EARTH_RADIUS_METERS = 6_371_000;

    public GeoPoint {
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (!Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
    }

    /** Distância em linha reta (haversine) até outro ponto, em metros. */
    public double distanceMetersTo(GeoPoint other) {
        Objects.requireNonNull(other, "Target position is required");

        double latitudeDelta = Math.toRadians(other.latitude - latitude);
        double longitudeDelta = Math.toRadians(other.longitude - longitude);
        double thisLatitude = Math.toRadians(latitude);
        double otherLatitude = Math.toRadians(other.latitude);

        double haversine = Math.pow(Math.sin(latitudeDelta / 2), 2)
                + Math.cos(thisLatitude) * Math.cos(otherLatitude)
                * Math.pow(Math.sin(longitudeDelta / 2), 2);
        haversine = Math.max(0, Math.min(1, haversine));
        return 2 * EARTH_RADIUS_METERS
                * Math.atan2(Math.sqrt(haversine), Math.sqrt(1 - haversine));
    }
}
