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

class StructureMapperAgentTest {

    @Test
    void shouldInvokeChatClientAndPopulateStructuredFields() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(builder.build()).thenReturn(chatClient);
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenReturn("""
                        TICKET_NORMALIZADO:
                        Fallo de acceso con errores 502 para usuarios de ventas.

                        SINTOMAS_CLAVE:
                        - Timeout en login
                        - HTTP 502 intermitente
                        """);

        StructureMapperAgent agent = new StructureMapperAgent(builder);
        AgentState state = new AgentState();
        state.setCanalOrigen("portal");
        state.setTicketOriginal("No va el portal");

        AgentMessage result = agent.execute(state, "No va el portal");

        assertThat(result.name()).isEqualTo("normalizador_ticket");
        assertThat(state.getTicketNormalizado()).contains("errores 502");
        assertThat(state.getSintomasClave()).contains("Timeout en login", "HTTP 502 intermitente");
    }
}
