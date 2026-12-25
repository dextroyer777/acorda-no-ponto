package br.com.acordaponto.adapter.in.web;

import br.com.acordaponto.application.service.ArrivalPauseState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ServiceStateController.class)
class ServiceStateControllerTest {

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private ArrivalPauseState pauseState;

    @Test
    void showsThePause() throws Exception {
        when(pauseState.isPaused()).thenReturn(true);
        when(pauseState.pausedAt()).thenReturn(Instant.parse("2026-12-25T22:00:00Z"));
        when(pauseState.lastMovementAt()).thenReturn(Instant.parse("2026-12-25T21:59:00Z"));
        when(pauseState.movementThresholdMeters()).thenReturn(30.0);

        mvc.perform(get("/api/v1/service-state"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paused").value(true))
                .andExpect(jsonPath("$.pausedAt").value("2026-12-25T22:00:00Z"))
                .andExpect(jsonPath("$.lastMovementAt").value("2026-12-25T21:59:00Z"))
                .andExpect(jsonPath("$.movementThresholdMeters").value(30.0));
    }
}
