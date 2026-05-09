package com.soporte.triage;

import com.soporte.triage.state.AgentState;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record TriageResult(
        String triageId,
        String ticketId,
        String idempotencyKey,
        TriageStatus status,
        String reviewReason,
        OffsetDateTime createdAt,
        String canalOrigen,
        String ticketOriginal,
        String ticketNormalizado,
        String dominioTecnico,
        String urgencia,
        String impacto,
        String tipoProblema,
        String prioridadOperativa,
        String equipoDestino,
        String contextoTecnicoMinimo,
        List<String> sintomasClave,
        List<String> equiposSugeridos,
        Map<String, Double> confidenceByPhase,
        Map<String, Long> durationMsByPhase,
        String chatModelName,
        Map<String, String> rawOutputByPhase
) {
    public static TriageResult fromState(String triageId,
                                         String ticketId,
                                         String idempotencyKey,
                                         TriageStatus status,
                                         String reviewReason,
                                         AgentState state) {
        return new TriageResult(
                triageId,
                ticketId,
                idempotencyKey,
                status,
                reviewReason,
                OffsetDateTime.now(),
                state.getCanalOrigen(),
                state.getTicketOriginal(),
                state.getTicketNormalizado(),
                state.getDominioTecnico(),
                state.getUrgencia(),
                state.getImpacto(),
                state.getTipoProblema(),
                state.getPrioridadOperativa(),
                state.getEquipoDestino(),
                state.getContextoTecnicoMinimo(),
                List.copyOf(state.getSintomasClave()),
                List.copyOf(state.getEquiposSugeridos()),
                Map.copyOf(state.getConfidenceByPhase()),
                Map.copyOf(state.getDurationMsByPhase()),
                state.getChatModelName(),
                Map.copyOf(state.getRawOutputByPhase())
        );
    }
}
