package br.com.acordaponto;

import br.com.acordaponto.adapter.out.messaging.KafkaArrivalPublisher;
import br.com.acordaponto.domain.event.AlarmArrived;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Aplicação inteira montada, só com o Kafka trocado por um dublê. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:sqlite::memory:",
        "spring.datasource.hikari.maximum-pool-size=1",
        "spring.jpa.hibernate.ddl-auto=create",
        // o teste chama o publicador à mão; o agendado não pode correr junto
        "app.outbox.publish-delay-ms=3600000"
})
@AutoConfigureMockMvc
class ArrivalFlowTest {

    private static final String USER = "c0a80123-4567-4890-8123-456789abcdef";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private KafkaArrivalPublisher publisher;
    @MockitoBean
    private KafkaTemplate<Object, Object> kafka;

    @Test
    void alarmRingsOnceAndTheEventIsPublishedAfterMovement() throws Exception {
        when(kafka.send(any(), any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        mvc.perform(post("/api/v1/alarms").contentType(MediaType.APPLICATION_JSON).content("""
                        {"userId":"%s","name":"Casa","latitude":-23.561414,"longitude":-46.655881,"radiusMeters":200}
                        """.formatted(USER)))
                .andExpect(status().isCreated());

        report(-23.5700, 0);
        report(-23.5614, 1);
        report(-23.5614, 0);
        mvc.perform(get("/api/v1/alarms").param("userId", USER)).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/api/v1/service-state")).andExpect(jsonPath("$.paused").value(true));

        // pausado na chegada: o evento espera na outbox
        publisher.publishPending();
        verify(kafka, never()).send(any(), any(), any());

        report(-23.5650, 0);
        publisher.publishPending();
        publisher.publishPending();
        verify(kafka, times(1)).send(eq("alarm-arrived"), any(), any(AlarmArrived.class));
    }

    @Test
    void openApiDescribesTheService() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Acorda no Ponto API"));
    }

    private void report(double latitude, int expectedArrivals) throws Exception {
        mvc.perform(post("/api/v1/location-reports").contentType(MediaType.APPLICATION_JSON).content("""
                        {"userId":"%s","latitude":%s,"longitude":-46.655881}
                        """.formatted(USER, latitude)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.triggeredCount").value(expectedArrivals));
    }
}
