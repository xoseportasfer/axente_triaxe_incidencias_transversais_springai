package com.soporte.triage.agents;

import com.soporte.triage.rules.TriageRoutingRules;
import com.soporte.triage.state.AgentMessage;
import com.soporte.triage.state.AgentState;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class WelcomeGuideWriterAgent extends BaseAgent {

    public WelcomeGuideWriterAgent(ChatClient.Builder chatClientBuilder) {
        super(chatClientBuilder);
    }

    @Override
    public AgentMessage execute(AgentState state, String repoUrl) {
        String prompt = """
                Eres un Agente de Priorizacion y Enrutado.
                Con base en la clasificacion del ticket, decide prioridad operativa y equipo destino.
                El objetivo es que el equipo receptor pueda empezar sin retrabajo.
                Devuelve SIEMPRE en este formato:

                PRIORIDAD_OPERATIVA:
                <P1, P2, P3, P4>

                EQUIPO_DESTINO:
                <nombre del equipo>

                CONTEXTO_TECNICO_MINIMO:
                - <item>

                ACCION_RECOMENDADA:
                <paso inicial concreto para el equipo destino>

                CONFIANZA_DECISION:
                <numero entre 0 y 1>

                Contexto previo:
                %s
                
                %s
                """.formatted(buildConversationContext(state), buildStructuredContext(state));

        String content = chatClient().prompt()
                .system("Eres un coordinador de operaciones de soporte transversal.")
                .user(prompt)
                .call()
                .content();

        String prioridadLlm = extractSection(content, "PRIORIDAD_OPERATIVA:", "P3");
        String equipoLlm = extractSection(content, "EQUIPO_DESTINO:", "Mesa de soporte transversal");
        String contextoLlm = extractSection(content, "CONTEXTO_TECNICO_MINIMO:", "Sin contexto disponible");

        String prioridadFinal = sanitizePriority(prioridadLlm);
        if (prioridadFinal == null) {
            prioridadFinal = TriageRoutingRules.derivePriority(state);
        }

        String equipoFinal = sanitizeTeam(equipoLlm);
        if (equipoFinal == null) {
            equipoFinal = TriageRoutingRules.deriveTeam(state);
        }

        String contextoFinal = sanitizeContext(contextoLlm);
        if (contextoFinal == null) {
            contextoFinal = TriageRoutingRules.deriveContext(state);
        }

        state.setPrioridadOperativa(prioridadFinal);
        state.setEquipoDestino(equipoFinal);
        state.setContextoTecnicoMinimo(contextoFinal);
        state.getConfidenceByPhase().put("priorizador_enrutador_ticket", extractConfidence(content, "CONFIANZA_DECISION:", 0.7));
        recordRawPhase(state, "priorizador_enrutador_ticket", content);
        return new AgentMessage("priorizador_enrutador_ticket", content);
    }

    private String sanitizePriority(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (normalized.matches("^P[1-4]$")) {
            return normalized;
        }
        return null;
    }

    private String sanitizeTeam(String value) {
        if (value == null || value.isBlank() || "no disponible".equalsIgnoreCase(value.trim())) {
            return null;
        }
        return value.trim();
    }

    private String sanitizeContext(String value) {
        if (value == null || value.isBlank() || "no disponible".equalsIgnoreCase(value.trim())) {
            return null;
        }
        return value.trim();
    }
}
