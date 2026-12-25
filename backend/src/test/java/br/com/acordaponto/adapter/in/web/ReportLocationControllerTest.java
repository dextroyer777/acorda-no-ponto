package br.com.acordaponto.adapter.in.web;

import br.com.acordaponto.application.port.in.ReportLocationCommand;
import br.com.acordaponto.application.port.in.ReportLocationUseCase;
import br.com.acordaponto.domain.event.AlarmArrived;
import br.com.acordaponto.domain.model.GeoPoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportLocationController.class)
class ReportLocationControllerTest {

    private static final UUID USER = UUID.fromString("c0a80123-4567-4890-8123-456789abcdef");
    private static final String VALID = """
            {"userId":"c0a80123-4567-4890-8123-456789abcdef","latitude":-23.56,"longitude":-46.65}
            """;

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private ReportLocationUseCase reportLocation;

    @Test
    void returnsTheTriggeredAlarms() throws Exception {
        UUID alarm = UUID.randomUUID();
        when(reportLocation.report(new ReportLocationCommand(USER, new GeoPoint(-23.56, -46.65))))
                .thenReturn(List.of(new AlarmArrived(alarm, USER, "Casa", Instant.EPOCH)));

        mvc.perform(post("/api/v1/location-reports").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.triggeredCount").value(1))
                .andExpect(jsonPath("$.alarmIds[0]").value(alarm.toString()));
    }

    @Test
    void withoutArrivalsReturnsAnEmptyList() throws Exception {
        when(reportLocation.report(any())).thenReturn(List.of());

        mvc.perform(post("/api/v1/location-reports").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.triggeredCount").value(0))
                .andExpect(jsonPath("$.alarmIds").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"userId\":\"abc\",\"latitude\":0,\"longitude\":0}",
            "{\"userId\":\"c0a80123-4567-4890-8123-456789abcdef\",\"latitude\":-90.1,\"longitude\":0}",
            "{\"userId\":\"c0a80123-4567-4890-8123-456789abcdef\",\"latitude\":0,\"longitude\":180.1}"
    })
    void rejectsInvalidRequest(String body) throws Exception {
        mvc.perform(post("/api/v1/location-reports").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reportLocation);
    }
}
