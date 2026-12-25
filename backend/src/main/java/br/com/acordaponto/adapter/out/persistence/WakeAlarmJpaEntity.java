package br.com.acordaponto.adapter.out.persistence;

import br.com.acordaponto.domain.model.GeoPoint;
import br.com.acordaponto.domain.model.Geofence;
import br.com.acordaponto.domain.model.WakeAlarm;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "wake_alarms")
public class WakeAlarmJpaEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String geofenceName;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false)
    private double radiusMeters;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WakeAlarm.Status status;

    protected WakeAlarmJpaEntity() {
    }

    private WakeAlarmJpaEntity(WakeAlarm alarm) {
        id = alarm.id().toString();
        userId = alarm.userId().toString();
        geofenceName = alarm.geofence().name();
        latitude = alarm.geofence().center().latitude();
        longitude = alarm.geofence().center().longitude();
        radiusMeters = alarm.geofence().radiusMeters();
        status = alarm.status();
    }

    static WakeAlarmJpaEntity fromDomain(WakeAlarm alarm) {
        return new WakeAlarmJpaEntity(alarm);
    }

    WakeAlarm toDomain() {
        return new WakeAlarm(
                UUID.fromString(id),
                UUID.fromString(userId),
                new Geofence(geofenceName, new GeoPoint(latitude, longitude), radiusMeters),
                status);
    }

    String getId() {
        return id;
    }

    String getUserId() {
        return userId;
    }

    WakeAlarm.Status getStatus() {
        return status;
    }
}
