package com.soporte.triage.rules;

import com.soporte.triage.state.AgentState;

import java.util.List;
import java.util.Locale;

/**
 * Reglas deterministicas de prioridad y enrutado (fallback sin LLM).
 */
public final class TriageRoutingRules {

    private TriageRoutingRules() {
    }

    public static String derivePriority(String urgencia, String impacto, String tipoProblema) {
        String u = safeLower(urgencia);
        String imp = safeLower(impacto);
        String tipo = safeLower(tipoProblema);

        if ("incidente".equals(tipo) && ("alta".equals(u) || "alto".equals(imp))) {
            return "P1";
        }
        if ("alta".equals(u) || "alto".equals(imp)) {
            return "P2";
        }
        if ("cambio".equals(tipo) || "media".equals(u) || "medio".equals(imp)) {
            return "P3";
        }
        return "P4";
    }

    public static String derivePriority(AgentState state) {
        return derivePriority(state.getUrgencia(), state.getImpacto(), state.getTipoProblema());
    }

    public static String deriveTeam(String dominioTecnico, List<String> equiposSugeridos) {
        if (equiposSugeridos != null && !equiposSugeridos.isEmpty()) {
            return equiposSugeridos.get(0);
        }
        String dominio = safeLower(dominioTecnico);
        return switch (dominio) {
            case "red" -> "Networking Core";
            case "autenticacion" -> "IAM Platform";
            case "observabilidad" -> "SRE Observability";
            case "datos" -> "Data Platform";
            case "mensajeria" -> "Messaging Platform";
            case "plataforma" -> "Plataforma Core";
            default -> "Mesa de soporte transversal";
        };
    }

    public static String deriveTeam(AgentState state) {
        return deriveTeam(state.getDominioTecnico(), state.getEquiposSugeridos());
    }

    public static String deriveContext(AgentState state) {
        StringBuilder sb = new StringBuilder();
        sb.append("- Canal origen: ").append(defaultValue(state.getCanalOrigen(), "no disponible")).append("\n");
        sb.append("- Dominio tecnico: ").append(defaultValue(state.getDominioTecnico(), "no disponible")).append("\n");
        sb.append("- Urgencia/Impacto: ")
                .append(defaultValue(state.getUrgencia(), "no disponible"))
                .append("/")
                .append(defaultValue(state.getImpacto(), "no disponible"))
                .append("\n");
        if (!state.getSintomasClave().isEmpty()) {
            sb.append("- Sintoma principal: ").append(state.getSintomasClave().get(0));
        } else {
            sb.append("- Sintoma principal: pendiente de confirmar");
        }
        return sb.toString();
    }

    private static String safeLower(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static String defaultValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
