package br.com.acordaponto.adapter.in.web;

import br.com.acordaponto.application.port.in.ListActiveWakeAlarmsUseCase;
import br.com.acordaponto.application.port.in.RegisterWakeAlarmUseCase;
import br.com.acordaponto.domain.model.GeoPoint;
import br.com.acordaponto.domain.model.Geofence;
import br.com.acordaponto.domain.model.WakeAlarm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/alarms")
@Tag(name = "Alarmes")
public class WakeAlarmController {

    private final RegisterWakeAlarmUseCase registerWakeAlarm;
    private final ListActiveWakeAlarmsUseCase listActiveWakeAlarms;

    public WakeAlarmController(
            RegisterWakeAlarmUseCase registerWakeAlarm,
            ListActiveWakeAlarmsUseCase listActiveWakeAlarms) {
        this.registerWakeAlarm = registerWakeAlarm;
        this.listActiveWakeAlarms = listActiveWakeAlarms;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um alarme associado a uma geofence")
    public WakeAlarmResponse create(@Valid @RequestBody CreateWakeAlarmRequest request) {
        Geofence geofence = new Geofence(
                request.name(),
                new GeoPoint(request.latitude(), request.longitude()),
                request.radiusMeters());
        WakeAlarm alarm = registerWakeAlarm.register(request.userId(), geofence);
        return WakeAlarmResponse.from(alarm);
    }

    @GetMapping
    @Operation(summary = "Lista os alarmes ativos de um usuário")
    public List<WakeAlarmResponse> listActive(@RequestParam UUID userId) {
        return listActiveWakeAlarms.list(userId).stream()
                .map(WakeAlarmResponse::from)
                .toList();
    }
}