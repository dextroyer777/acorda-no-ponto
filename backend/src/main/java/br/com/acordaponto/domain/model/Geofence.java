package br.com.acordaponto.domain.model;

import java.util.Objects;

public record Geofence(String name, GeoPoint center, double radiusMeters) {

    public Geofence {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Geofence name is required");
        }
        Objects.requireNonNull(center, "Geofence center is required");
        if (!Double.isFinite(radiusMeters) || radiusMeters <= 0) {
            throw new IllegalArgumentException("Geofence radius must be positive");
        }
    }

    public boolean contains(GeoPoint point) {
        Objects.requireNonNull(point, "Position is required");
        return center.distanceMetersTo(point) <= radiusMeters;
    }
}
