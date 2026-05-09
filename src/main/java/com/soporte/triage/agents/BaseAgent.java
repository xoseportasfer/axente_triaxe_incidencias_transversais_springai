package com.soporte.triage.agents;

import com.soporte.triage.state.AgentMessage;
import com.soporte.triage.state.AgentState;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

public abstract class BaseAgent {

    private final ChatClient chatClient;

    protected BaseAgent(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    protected String buildConversationContext(AgentState state) {
        StringBuilder sb = new StringBuilder();
        for (AgentMessage msg : state.getMessages()) {
            sb.append("[").append(msg.name()).append("]\n")
                    .append(msg.content()).append("\n\n");
        }
        return sb.toString();
    }

    protected String buildStructuredContext(AgentState state) {
        String canal = valueOrDefault(state.getCanalOrigen());
        String ticketOriginal = valueOrDefault(state.getTicketOriginal());
        String ticketNormalizado = valueOrDefault(state.getTicketNormalizado());
        String dominioTecnico = valueOrDefault(state.getDominioTecnico());
        String urgencia = valueOrDefault(state.getUrgencia());
        String impacto = valueOrDefault(state.getImpacto());
        String tipoProblema = valueOrDefault(state.getTipoProblema());
        String prioridad = valueOrDefault(state.getPrioridadOperativa());
        String equipoDestino = valueOrDefault(state.getEquipoDestino());
        String contextoMinimo = valueOrDefault(state.getContextoTecnicoMinimo());
        String sintomas = joinListOrDefault(state.getSintomasClave());
        String equiposSugeridos = joinListOrDefault(state.getEquiposSugeridos());

        return """
                DATOS ESTRUCTURADOS:
                - canalOrigen: %s
                - ticketOriginal: %s
                - ticketNormalizado: %s
                - dominioTecnico: %s
                - urgencia: %s
                - impacto: %s
                - tipoProblema: %s
                - prioridadOperativa: %s
                - equipoDestino: %s
                - sintomasClave: %s
                - equiposSugeridos: %s
                - contextoTecnicoMinimo: %s
                """.formatted(
                canal,
                ticketOriginal,
                ticketNormalizado,
                dominioTecnico,
                urgencia,
                impacto,
                tipoProblema,
                prioridad,
                equipoDestino,
                sintomas,
                equiposSugeridos,
                contextoMinimo
        );
    }

    protected List<String> parseBulletLines(String value) {
        return value.lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .map(line -> line.replaceFirst("^[\\-\\*\\d\\.\\)\\s]+", "").trim())
                .filter(line -> !line.isBlank())
                .toList();
    }

    protected String extractSection(String text, String startToken, String fallback) {
        int start = text.indexOf(startToken);
        if (start < 0) {
            return fallback;
        }
        int sectionStart = start + startToken.length();
        int nextToken = text.indexOf("\n\n", sectionStart);
        if (nextToken < 0) {
            nextToken = text.length();
        }
        String value = text.substring(sectionStart, nextToken).trim();
        return value.isBlank() ? fallback : value;
    }

    protected double extractConfidence(String text, String token, double fallback) {
        String raw = extractSection(text, token, Double.toString(fallback));
        try {
            double value = Double.parseDouble(raw.replace(",", ".").trim());
            if (value < 0.0 || value > 1.0) {
                return fallback;
            }
            return value;
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private String joinListOrDefault(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "no disponible";
        }
        return String.join("; ", values);
    }

    private String valueOrDefault(String value) {
        return value == null || value.isBlank() ? "no disponible" : value;
    }

    protected ChatClient chatClient() {
        return chatClient;
    }

    protected void recordRawPhase(AgentState state, String phaseName, String rawContent) {
        if (rawContent != null) {
            state.getRawOutputByPhase().put(phaseName, rawContent);
        }
    }

    public abstract AgentMessage execute(AgentState state, String repoUrl);
}
