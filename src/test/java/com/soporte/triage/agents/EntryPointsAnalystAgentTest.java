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

class EntryPointsAnalystAgentTest {

    @Test
    void shouldExtractEntryPointsAndApiRoutes() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(builder.build()).thenReturn(chatClient);
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenReturn("""
                        DOMINIO_TECNICO:
                        autenticacion

                        URGENCIA:
                        alta

                        IMPACTO:
                        alto

                        TIPO_PROBLEMA:
                        incidente

                        EQUIPOS_SUGERIDOS:
                        - IAM Platform
                        - SRE Auth
                        """);

        EntryPointsAnalystAgent agent = new EntryPointsAnalystAgent(builder);
        AgentState state = new AgentState();
        state.addMessage(new AgentMessage("normalizador_ticket", "contexto"));

        AgentMessage result = agent.execute(state, "ticket");

        assertThat(result.name()).isEqualTo("clasificador_ticket");
        assertThat(state.getDominioTecnico()).isEqualTo("autenticacion");
        assertThat(state.getUrgencia()).isEqualTo("alta");
        assertThat(state.getImpacto()).isEqualTo("alto");
        assertThat(state.getTipoProblema()).isEqualTo("incidente");
        assertThat(state.getEquiposSugeridos()).contains("IAM Platform", "SRE Auth");
    }
}
