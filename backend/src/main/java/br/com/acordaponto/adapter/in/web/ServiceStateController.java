package br.com.acordaponto.adapter.in.web;

import br.com.acordaponto.application.service.ArrivalPauseState;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/service-state")
@Tag(name = "Estado do serviço")
public class ServiceStateController {

    private final ArrivalPauseState pauseState;

    public ServiceStateController(ArrivalPauseState pauseState) {
        this.pauseState = pauseState;
    }

    @GetMapping
    @Operation(summary = "Retorna o timestamp de pausa na chegada e o estado de deslocamento")
    public ServiceStateResponse state() {
        return new ServiceStateResponse(
                pauseState.isPaused(),
                pauseState.pausedAt(),
                pauseState.lastMovementAt(),
                pauseState.movementThresholdMeters());
    }

    public record ServiceStateResponse(
            boolean paused,
            Instant pausedAt,
            Instant lastMovementAt,
            double movementThresholdMeters) {
    }
}
