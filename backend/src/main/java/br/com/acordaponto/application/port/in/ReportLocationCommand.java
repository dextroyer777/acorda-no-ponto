package br.com.acordaponto.application.port.in;

import br.com.acordaponto.domain.model.GeoPoint;

import java.util.Objects;
import java.util.UUID;

public record ReportLocationCommand(UUID userId, GeoPoint position) {

    public ReportLocationCommand {
        Objects.requireNonNull(userId, "User id is required");
        Objects.requireNonNull(position, "Position is required");
    }
}
