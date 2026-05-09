package com.soporte.triage.agents;

import com.soporte.triage.state.AgentMessage;
import com.soporte.triage.state.AgentState;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class StructureMapperAgent extends BaseAgent {

    public StructureMapperAgent(ChatClient.Builder chatClientBuilder) {
        super(chatClientBuilder);
    }

    @Override
    public AgentMessage execute(AgentState state, String repoUrl) {
        String prompt = """
                Eres un Agente Normalizador de Tickets de soporte.
                Recibirás un ticket con ruido procedente de portal, correo o chat.
                Tu objetivo es normalizarlo para que soporte técnico pueda consumirlo con un formato único.
                Limpia saludos, firma y ruido no técnico.
                Devuelve SIEMPRE en este formato:

                TICKET_NORMALIZADO:
                <resumen claro en 4-8 lineas>

                SINTOMAS_CLAVE:
                - <item>

                DATOS_FALTANTES:
                - <item o "sin datos faltantes criticos">

                CONFIANZA_DECISION:
                <numero entre 0 y 1>

                Canal de entrada: %s
                Ticket original:
                %s
                """.formatted(state.getCanalOrigen(), state.getTicketOriginal());

        String content = chatClient().prompt()
                .system("Eres experto en operaciones de soporte y normalizacion de tickets.")
                .user(prompt)
                .call()
                .content();

        state.setTicketNormalizado(extractSection(content, "TICKET_NORMALIZADO:", "Ticket no normalizado"));
        state.getSintomasClave().clear();
        state.getSintomasClave().addAll(parseBulletLines(extractSection(content, "SINTOMAS_CLAVE:", "")));
        state.getConfidenceByPhase().put("normalizador_ticket", extractConfidence(content, "CONFIANZA_DECISION:", 0.7));
        recordRawPhase(state, "normalizador_ticket", content);
        return new AgentMessage("normalizador_ticket", content);
    }
}
