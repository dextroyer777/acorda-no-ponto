package br.com.acordaponto.application.port.in;

import br.com.acordaponto.domain.model.GeoPoint;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportLocationCommandTest {

    @Test
    void requiresUserAndPosition() {
        assertThrows(NullPointerException.class, () -> new ReportLocationCommand(null, new GeoPoint(0, 0)));
        assertThrows(NullPointerException.class, () -> new ReportLocationCommand(UUID.randomUUID(), null));
    }
}
