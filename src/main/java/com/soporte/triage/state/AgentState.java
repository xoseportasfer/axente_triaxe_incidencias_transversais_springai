package com.soporte.triage.state;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AgentState {

    private final List<AgentMessage> messages = new ArrayList<>();
    private final List<String> sintomasClave = new ArrayList<>();
    private final List<String> equiposSugeridos = new ArrayList<>();
    private final Map<String, Integer> retryCountByAgent = new LinkedHashMap<>();
    private final Map<String, String> lastErrorByAgent = new LinkedHashMap<>();
    private final Map<String, Double> confidenceByPhase = new LinkedHashMap<>();
    private final Map<String, Long> durationMsByPhase = new LinkedHashMap<>();
    private final Map<String, String> rawOutputByPhase = new LinkedHashMap<>();
    private String next;
    private String chatModelName;
    private String canalOrigen;
    private String ticketOriginal;
    private String ticketNormalizado;
    private String dominioTecnico;
    private String urgencia;
    private String impacto;
    private String tipoProblema;
    private String prioridadOperativa;
    private String equipoDestino;
    private String contextoTecnicoMinimo;

    public List<AgentMessage> getMessages() {
        return messages;
    }

    public void addMessage(AgentMessage message) {
        messages.add(message);
    }

    public String getNext() {
        return next;
    }

    public void setNext(String next) {
        this.next = next;
    }

    public List<String> getSintomasClave() {
        return sintomasClave;
    }

    public List<String> getEquiposSugeridos() {
        return equiposSugeridos;
    }

    public String getCanalOrigen() {
        return canalOrigen;
    }

    public void setCanalOrigen(String canalOrigen) {
        this.canalOrigen = canalOrigen;
    }

    public String getTicketOriginal() {
        return ticketOriginal;
    }

    public void setTicketOriginal(String ticketOriginal) {
        this.ticketOriginal = ticketOriginal;
    }

    public String getTicketNormalizado() {
        return ticketNormalizado;
    }

    public void setTicketNormalizado(String ticketNormalizado) {
        this.ticketNormalizado = ticketNormalizado;
    }

    public String getDominioTecnico() {
        return dominioTecnico;
    }

    public void setDominioTecnico(String dominioTecnico) {
        this.dominioTecnico = dominioTecnico;
    }

    public String getUrgencia() {
        return urgencia;
    }

    public void setUrgencia(String urgencia) {
        this.urgencia = urgencia;
    }

    public String getImpacto() {
        return impacto;
    }

    public void setImpacto(String impacto) {
        this.impacto = impacto;
    }

    public String getTipoProblema() {
        return tipoProblema;
    }

    public void setTipoProblema(String tipoProblema) {
        this.tipoProblema = tipoProblema;
    }

    public String getPrioridadOperativa() {
        return prioridadOperativa;
    }

    public void setPrioridadOperativa(String prioridadOperativa) {
        this.prioridadOperativa = prioridadOperativa;
    }

    public String getEquipoDestino() {
        return equipoDestino;
    }

    public void setEquipoDestino(String equipoDestino) {
        this.equipoDestino = equipoDestino;
    }

    public String getContextoTecnicoMinimo() {
        return contextoTecnicoMinimo;
    }

    public void setContextoTecnicoMinimo(String contextoTecnicoMinimo) {
        this.contextoTecnicoMinimo = contextoTecnicoMinimo;
    }

    public void registerFailure(String agentName, String errorMessage) {
        retryCountByAgent.merge(agentName, 1, Integer::sum);
        lastErrorByAgent.put(agentName, errorMessage);
    }

    public int getRetryCount(String agentName) {
        return retryCountByAgent.getOrDefault(agentName, 0);
    }

    public String getLastError(String agentName) {
        return lastErrorByAgent.get(agentName);
    }

    public Map<String, Integer> getRetryCountByAgent() {
        return retryCountByAgent;
    }

    public Map<String, Double> getConfidenceByPhase() {
        return confidenceByPhase;
    }

    public Map<String, Long> getDurationMsByPhase() {
        return durationMsByPhase;
    }

    public Map<String, String> getRawOutputByPhase() {
        return rawOutputByPhase;
    }

    public String getChatModelName() {
        return chatModelName;
    }

    public void setChatModelName(String chatModelName) {
        this.chatModelName = chatModelName;
    }
}
