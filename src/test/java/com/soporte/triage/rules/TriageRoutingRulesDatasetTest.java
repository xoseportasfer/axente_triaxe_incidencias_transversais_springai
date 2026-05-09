package com.soporte.triage.rules;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regresion de reglas deterministas (independiente del modelo LLM).
 * Si cambia la salida del modelo, las prioridades/equipos fallback deben seguir coincidiendo con el dataset.
 */
class TriageRoutingRulesDatasetTest {

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Dataset(List<RoutingCase> cases) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record RoutingCase(
            String id,
            String urgencia,
            String impacto,
            String tipoProblema,
            String dominioTecnico,
            List<String> equiposSugeridos,
            String expectedPrioridad,
            String expectedEquipo
    ) {
    }

    @Test
    void routingDatasetMatchesDeterministicRules() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        InputStream in = getClass().getResourceAsStream("/triage-eval/routing-dataset.json");
        assertThat(in).isNotNull();
        Dataset dataset = mapper.readValue(in, Dataset.class);

        for (RoutingCase c : dataset.cases) {
            String prioridad = TriageRoutingRules.derivePriority(c.urgencia(), c.impacto(), c.tipoProblema());
            String equipo = TriageRoutingRules.deriveTeam(c.dominioTecnico(), c.equiposSugeridos());

            assertThat(prioridad)
                    .as("prioridad para caso " + c.id())
                    .isEqualTo(c.expectedPrioridad());
            assertThat(equipo)
                    .as("equipo para caso " + c.id())
                    .isEqualTo(c.expectedEquipo());
        }
    }
}
