package com.soporte.triage;

import com.soporte.triage.agents.EntryPointsAnalystAgent;
import com.soporte.triage.agents.TriageManagerAgent;
import com.soporte.triage.agents.StructureMapperAgent;
import com.soporte.triage.agents.WelcomeGuideWriterAgent;
import com.soporte.triage.config.WorkflowProperties;
import com.soporte.triage.state.AgentMessage;
import com.soporte.triage.state.AgentState;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TriageProcessingServiceTest {

    @Test
    void shouldReturnSameResultForDuplicateTicketByIdempotency() {
        TriageManagerAgent manager = new TriageManagerAgent();
        StructureMapperAgent normalizer = mock(StructureMapperAgent.class);
        EntryPointsAnalystAgent classifier = mock(EntryPointsAnalystAgent.class);
        WelcomeGuideWriterAgent router = mock(WelcomeGuideWriterAgent.class);
        WorkflowProperties properties = new WorkflowProperties();
        properties.setConfidenceThreshold(0.65);

        when(normalizer.execute(any(AgentState.class), any(String.class)))
                .thenAnswer(invocation -> {
                    AgentState state = invocation.getArgument(0);
                    state.setTicketNormalizado("normalizado");
                    state.getConfidenceByPhase().put("normalizador_ticket", 0.9);
                    return new AgentMessage("normalizador_ticket", "ok");
                });
        when(classifier.execute(any(AgentState.class), any(String.class)))
                .thenAnswer(invocation -> {
                    AgentState state = invocation.getArgument(0);
                    state.setDominioTecnico("autenticacion");
                    state.setUrgencia("alta");
                    state.setImpacto("alto");
                    state.setTipoProblema("incidente");
                    state.getConfidenceByPhase().put("clasificador_ticket", 0.9);
                    return new AgentMessage("clasificador_ticket", "ok");
                });
        when(router.execute(any(AgentState.class), any(String.class)))
                .thenAnswer(invocation -> {
                    AgentState state = invocation.getArgument(0);
                    state.setPrioridadOperativa("P1");
                    state.setEquipoDestino("IAM Platform");
                    state.setContextoTecnicoMinimo("contexto");
                    state.getConfidenceByPhase().put("priorizador_enrutador_ticket", 0.9);
                    return new AgentMessage("priorizador_enrutador_ticket", "ok");
                });

        TriageReportWriter reportWriter = mock(TriageReportWriter.class);
        TriageProcessingService service = new TriageProcessingService(manager, normalizer, classifier, router, properties,
                reportWriter, "mistral");
        TriageRequest request = new TriageRequest("INC-1", "portal", "login", "fallo login");

        TriageResult first = service.process(request);
        TriageResult second = service.process(request);

        assertThat(second.triageId()).isEqualTo(first.triageId());
        assertThat(service.getMetrics().duplicateRequests()).isEqualTo(1);
    }

    @Test
    void shouldSendToPendingReviewWhenConfidenceIsLow() {
        TriageManagerAgent manager = new TriageManagerAgent();
        StructureMapperAgent normalizer = mock(StructureMapperAgent.class);
        EntryPointsAnalystAgent classifier = mock(EntryPointsAnalystAgent.class);
        WelcomeGuideWriterAgent router = mock(WelcomeGuideWriterAgent.class);
        WorkflowProperties properties = new WorkflowProperties();
        properties.setConfidenceThreshold(0.65);

        when(normalizer.execute(any(AgentState.class), any(String.class)))
                .thenAnswer(invocation -> {
                    AgentState state = invocation.getArgument(0);
                    state.setTicketNormalizado("normalizado");
                    state.getConfidenceByPhase().put("normalizador_ticket", 0.4);
                    return new AgentMessage("normalizador_ticket", "ok");
                });
        when(classifier.execute(any(AgentState.class), any(String.class)))
                .thenAnswer(invocation -> {
                    AgentState state = invocation.getArgument(0);
                    state.setDominioTecnico("red");
                    state.setUrgencia("media");
                    state.setImpacto("medio");
                    state.setTipoProblema("incidente");
                    state.getConfidenceByPhase().put("clasificador_ticket", 0.7);
                    return new AgentMessage("clasificador_ticket", "ok");
                });
        when(router.execute(any(AgentState.class), any(String.class)))
                .thenAnswer(invocation -> {
                    AgentState state = invocation.getArgument(0);
                    state.setPrioridadOperativa("P3");
                    state.setEquipoDestino("Networking Core");
                    state.setContextoTecnicoMinimo("contexto");
                    state.getConfidenceByPhase().put("priorizador_enrutador_ticket", 0.8);
                    return new AgentMessage("priorizador_enrutador_ticket", "ok");
                });

        TriageReportWriter reportWriter = mock(TriageReportWriter.class);
        TriageProcessingService service = new TriageProcessingService(manager, normalizer, classifier, router, properties,
                reportWriter, "mistral");
        TriageResult result = service.process(new TriageRequest("INC-2", "chat", "red", "fallo red"));

        assertThat(result.status()).isEqualTo(TriageStatus.PENDING_REVIEW);
        assertThat(service.getPendingReview()).extracting(TriageResult::triageId).contains(result.triageId());
    }
}
