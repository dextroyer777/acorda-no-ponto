package br.com.acordaponto.adapter.in.web;

import br.com.acordaponto.application.port.in.ListActiveWakeAlarmsUseCase;
import br.com.acordaponto.application.port.in.RegisterWakeAlarmUseCase;
import br.com.acordaponto.domain.model.GeoPoint;
import br.com.acordaponto.domain.model.Geofence;
import br.com.acordaponto.domain.model.WakeAlarm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WakeAlarmController.class)
class WakeAlarmControllerTest {

    private static final UUID USER = UUID.fromString("c0a80123-4567-4890-8123-456789abcdef");
    private static final Geofence GEOFENCE = new Geofence("Casa", new GeoPoint(-23.56, -46.65), 200);
    private static final WakeAlarm ALARM =
            new WakeAlarm(UUID.randomUUID(), USER, GEOFENCE, WakeAlarm.Status.ACTIVE);
    private static final String VALID = """
            {"userId":"c0a80123-4567-4890-8123-456789abcdef","name":"Casa",
             "latitude":-23.56,"longitude":-46.65,"radiusMeters":200}
            """;

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private RegisterWakeAlarmUseCase register;
    @MockitoBean
    private ListActiveWakeAlarmsUseCase list;

    @Test
    void createsAlarm() throws Exception {
        when(register.register(USER, GEOFENCE)).thenReturn(ALARM);

        mvc.perform(post("/api/v1/alarms").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ALARM.id().toString()))
                .andExpect(jsonPath("$.userId").value(USER.toString()))
                .andExpect(jsonPath("$.name").value("Casa"))
                .andExpect(jsonPath("$.latitude").value(-23.56))
                .andExpect(jsonPath("$.longitude").value(-46.65))
                .andExpect(jsonPath("$.radiusMeters").value(200))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(register).register(USER, GEOFENCE);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"userId\":null,\"name\":\"Casa\",\"latitude\":0,\"longitude\":0,\"radiusMeters\":200}",
            "{\"userId\":\"c0a80123-4567-4890-8123-456789abcdef\",\"name\":\" \",\"latitude\":0,\"longitude\":0,\"radiusMeters\":200}",
            "{\"userId\":\"c0a80123-4567-4890-8123-456789abcdef\",\"name\":\"Casa\",\"latitude\":91,\"longitude\":0,\"radiusMeters\":200}",
            "{\"userId\":\"c0a80123-4567-4890-8123-456789abcdef\",\"name\":\"Casa\",\"latitude\":0,\"longitude\":-181,\"radiusMeters\":200}",
            "{\"userId\":\"c0a80123-4567-4890-8123-456789abcdef\",\"name\":\"Casa\",\"latitude\":0,\"longitude\":0,\"radiusMeters\":0}",
            "isto não é json"
    })
    void rejectsInvalidRequest(String body) throws Exception {
        mvc.perform(post("/api/v1/alarms").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(register);
    }

    @Test
    void businessRuleErrorBecomesBadRequestWithItsMessage() throws Exception {
        when(register.register(any(), any())).thenThrow(new IllegalArgumentException("Regra violada"));

        mvc.perform(post("/api/v1/alarms").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Regra violada"));
    }

    @Test
    void listsActiveAlarms() throws Exception {
        when(list.list(USER)).thenReturn(List.of(ALARM));

        mvc.perform(get("/api/v1/alarms").param("userId", USER.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(ALARM.id().toString()));
    }

    @Test
    void listingRequiresAValidUser() throws Exception {
        mvc.perform(get("/api/v1/alarms")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/alarms").param("userId", "abc")).andExpect(status().isBadRequest());

        verifyNoInteractions(list);
    }
}
