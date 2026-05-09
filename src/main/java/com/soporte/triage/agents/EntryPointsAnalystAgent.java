package com.soporte.triage.agents;

import com.soporte.triage.state.AgentMessage;
import com.soporte.triage.state.AgentState;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class EntryPointsAnalystAgent extends BaseAgent {

    public EntryPointsAnalystAgent(ChatClient.Builder chatClientBuilder) {
        super(chatClientBuilder);
    }

    @Override
    public AgentMessage execute(AgentState state, String repoUrl) {
        String prompt = """
                Eres un Agente Clasificador de incidencias transversales.
                Analiza el ticket normalizado y clasificalo para triage.
                Devuelve SIEMPRE en este formato:

                DOMINIO_TECNICO:
                <red, autenticacion, observabilidad, datos, mensajeria, plataforma, otro>

                URGENCIA:
                <alta, media, baja>

                IMPACTO:
                <alto, medio, bajo>

                TIPO_PROBLEMA:
                <incidente, consulta, cambio>

                EQUIPOS_SUGERIDOS:
                - <item>

                CONFIANZA_DECISION:
                <numero entre 0 y 1>

                Contexto previo:
                %s
                
                %s
                """.formatted(buildConversationContext(state), buildStructuredContext(state));

        String content = chatClient().prompt()
                .system("Clasificas incidencias de soporte para triage operativo.")
                .user(prompt)
                .call()
                .content();

        state.setDominioTecnico(extractSection(content, "DOMINIO_TECNICO:", "otro"));
        state.setUrgencia(extractSection(content, "URGENCIA:", "media"));
        state.setImpacto(extractSection(content, "IMPACTO:", "medio"));
        state.setTipoProblema(extractSection(content, "TIPO_PROBLEMA:", "consulta"));
        state.getEquiposSugeridos().clear();
        state.getEquiposSugeridos().addAll(parseBulletLines(extractSection(content, "EQUIPOS_SUGERIDOS:", "")));
        state.getConfidenceByPhase().put("clasificador_ticket", extractConfidence(content, "CONFIANZA_DECISION:", 0.65));
        recordRawPhase(state, "clasificador_ticket", content);
        return new AgentMessage("clasificador_ticket", content);
    }
}
