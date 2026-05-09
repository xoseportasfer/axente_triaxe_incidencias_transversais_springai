package com.soporte.triage.agents;

import com.soporte.triage.state.AgentMessage;
import com.soporte.triage.state.AgentState;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WelcomeGuideWriterAgentTest {

    @Test
    void shouldGenerateRoutingProposalUsingChatClient() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(builder.build()).thenReturn(chatClient);
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenReturn("""
                        PRIORIDAD_OPERATIVA:
                        P1

                        EQUIPO_DESTINO:
                        SRE Auth

                        CONTEXTO_TECNICO_MINIMO:
                        - Error 502 en /login
                        - Inicio de fallo a las 08:10
                        """);

        WelcomeGuideWriterAgent agent = new WelcomeGuideWriterAgent(builder);
        AgentState state = new AgentState();
        state.addMessage(new AgentMessage("clasificador_ticket", "analisis previo"));
        state.setDominioTecnico("autenticacion");
        state.setUrgencia("alta");

        AgentMessage result = agent.execute(state, "ticket");

        assertThat(result.name()).isEqualTo("priorizador_enrutador_ticket");
        assertThat(state.getPrioridadOperativa()).isEqualTo("P1");
        assertThat(state.getEquipoDestino()).isEqualTo("SRE Auth");
        assertThat(state.getContextoTecnicoMinimo()).contains("Error 502");
    }

    @Test
    void shouldApplyDeterministicFallbackWhenLlmOutputIsInvalid() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(builder.build()).thenReturn(chatClient);
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenReturn("""
                        PRIORIDAD_OPERATIVA:
                        critica

                        EQUIPO_DESTINO:
                        no disponible

                        CONTEXTO_TECNICO_MINIMO:
                        no disponible
                        """);

        WelcomeGuideWriterAgent agent = new WelcomeGuideWriterAgent(builder);
        AgentState state = new AgentState();
        state.setCanalOrigen("correo");
        state.setDominioTecnico("autenticacion");
        state.setUrgencia("alta");
        state.setImpacto("alto");
        state.setTipoProblema("incidente");
        state.getSintomasClave().add("Error 401 generalizado");

        agent.execute(state, "ticket");

        assertThat(state.getPrioridadOperativa()).isEqualTo("P1");
        assertThat(state.getEquipoDestino()).isEqualTo("IAM Platform");
        assertThat(state.getContextoTecnicoMinimo()).contains("Canal origen: correo");
    }
}
