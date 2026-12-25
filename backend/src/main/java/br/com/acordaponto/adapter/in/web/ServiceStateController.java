package br.com.acordaponto.adapter.in.web;

import br.com.acordaponto.application.service.PublishRetryState;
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

    private final PublishRetryState retryState;

    public ServiceStateController(PublishRetryState retryState) {
        this.retryState = retryState;
    }

    @GetMapping
    @Operation(summary = "Mostra se a publicação de eventos está esperando para tentar de novo")
    public ServiceStateResponse state() {
        PublishRetryState.Snapshot snapshot = retryState.snapshot();
        return new ServiceStateResponse(snapshot.paused(), snapshot.pausedAt(), snapshot.retryAt());
    }

    public record ServiceStateResponse(boolean paused, Instant pausedAt, Instant retryAt) {
    }
}
