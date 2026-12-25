package br.com.acordaponto.adapter.in.web;

import br.com.acordaponto.application.port.in.ReportLocationCommand;
import br.com.acordaponto.application.port.in.ReportLocationUseCase;
import br.com.acordaponto.domain.event.AlarmArrived;
import br.com.acordaponto.domain.model.GeoPoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/location-reports")
@Tag(name = "Localização")
public class ReportLocationController {

    private final ReportLocationUseCase reportLocation;

    public ReportLocationController(ReportLocationUseCase reportLocation) {
        this.reportLocation = reportLocation;
    }

    @PostMapping
    @Operation(summary = "Avalia a posição e dispara alarmes ao chegar à geofence")
    public LocationReportResponse report(@Valid @RequestBody ReportLocationRequest request) {
        List<AlarmArrived> arrivals = reportLocation.report(new ReportLocationCommand(
                request.userId(),
                new GeoPoint(request.latitude(), request.longitude())));
        return new LocationReportResponse(
                arrivals.size(),
                arrivals.stream().map(AlarmArrived::alarmId).toList());
    }

    public record LocationReportResponse(int triggeredCount, List<UUID> alarmIds) {
    }
}
