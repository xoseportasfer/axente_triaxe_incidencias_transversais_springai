package com.soporte.triage.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "triage.workflow")
public class WorkflowProperties {

    private int recursionLimit = 30;
    private int maxRetriesPerAgent = 1;
    private List<String> phases = new ArrayList<>(List.of(
            "normalizador_ticket",
            "clasificador_ticket",
            "priorizador_enrutador_ticket"
    ));
    private String outputFile = "resultados_agente_triaxe_incidencias.md";
    private String defaultTicketChannel = "portal";
    private String defaultTicketPayload = "No tenemos acceso al portal corporativo. Usuarios de ventas reportan timeout desde las 08:10 y errores 502 intermitentes. Impacta alta operativa.";
    private boolean cliEnabled = false;
    private double confidenceThreshold = 0.65;
    private long retryInitialBackoffMs = 250;
    private int retryBackoffMultiplier = 2;

    public int getRecursionLimit() {
        return recursionLimit;
    }

    public void setRecursionLimit(int recursionLimit) {
        this.recursionLimit = recursionLimit;
    }

    public int getMaxRetriesPerAgent() {
        return maxRetriesPerAgent;
    }

    public void setMaxRetriesPerAgent(int maxRetriesPerAgent) {
        this.maxRetriesPerAgent = maxRetriesPerAgent;
    }

    public List<String> getPhases() {
        return phases;
    }

    public void setPhases(List<String> phases) {
        this.phases = phases;
    }

    public String getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(String outputFile) {
        this.outputFile = outputFile;
    }

    public String getDefaultTicketChannel() {
        return defaultTicketChannel;
    }

    public void setDefaultTicketChannel(String defaultTicketChannel) {
        this.defaultTicketChannel = defaultTicketChannel;
    }

    public String getDefaultTicketPayload() {
        return defaultTicketPayload;
    }

    public void setDefaultTicketPayload(String defaultTicketPayload) {
        this.defaultTicketPayload = defaultTicketPayload;
    }

    public boolean isCliEnabled() {
        return cliEnabled;
    }

    public void setCliEnabled(boolean cliEnabled) {
        this.cliEnabled = cliEnabled;
    }

    public double getConfidenceThreshold() {
        return confidenceThreshold;
    }

    public void setConfidenceThreshold(double confidenceThreshold) {
        this.confidenceThreshold = confidenceThreshold;
    }

    public long getRetryInitialBackoffMs() {
        return retryInitialBackoffMs;
    }

    public void setRetryInitialBackoffMs(long retryInitialBackoffMs) {
        this.retryInitialBackoffMs = retryInitialBackoffMs;
    }

    public int getRetryBackoffMultiplier() {
        return retryBackoffMultiplier;
    }

    public void setRetryBackoffMultiplier(int retryBackoffMultiplier) {
        this.retryBackoffMultiplier = retryBackoffMultiplier;
    }
}
