package com.soporte.triage;

import com.soporte.triage.agents.EntryPointsAnalystAgent;
import com.soporte.triage.agents.StructureMapperAgent;
import com.soporte.triage.agents.TriageManagerAgent;
import com.soporte.triage.agents.WelcomeGuideWriterAgent;
import com.soporte.triage.config.WorkflowProperties;
import com.soporte.triage.state.AgentMessage;
import com.soporte.triage.state.AgentState;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TriageProcessingService {

    private final TriageManagerAgent managerAgent;
    private final StructureMapperAgent structureMapperAgent;
    private final EntryPointsAnalystAgent entryPointsAnalystAgent;
    private final WelcomeGuideWriterAgent welcomeGuideWriterAgent;
    private final WorkflowProperties workflowProperties;
    private final TriageReportWriter triageReportWriter;
    private final String ollamaChatModel;

    private final Map<String, TriageResult> byId = new ConcurrentHashMap<>();
    private final Map<String, TriageResult> byIdempotencyKey = new ConcurrentHashMap<>();
    private final ConcurrentLinkedQueue<TriageResult> pendingReviewQueue = new ConcurrentLinkedQueue<>();

    private final AtomicLong totalProcessed = new AtomicLong();
    private final AtomicLong autoRouted = new AtomicLong();
    private final AtomicLong pendingReview = new AtomicLong();
    private final AtomicLong duplicateRequests = new AtomicLong();
    private final AtomicLong humanReviewed = new AtomicLong();

    public TriageProcessingService(TriageManagerAgent managerAgent,
                                   StructureMapperAgent structureMapperAgent,
                                   EntryPointsAnalystAgent entryPointsAnalystAgent,
                                   WelcomeGuideWriterAgent welcomeGuideWriterAgent,
                                   WorkflowProperties workflowProperties,
                                   TriageReportWriter triageReportWriter,
                                   @Value("${spring.ai.ollama.chat.model:mistral}") String ollamaChatModel) {
        this.managerAgent = managerAgent;
        this.structureMapperAgent = structureMapperAgent;
        this.entryPointsAnalystAgent = entryPointsAnalystAgent;
        this.welcomeGuideWriterAgent = welcomeGuideWriterAgent;
        this.workflowProperties = workflowProperties;
        this.triageReportWriter = triageReportWriter;
        this.ollamaChatModel = ollamaChatModel;
    }

    public TriageResult process(TriageRequest request) {
        String idempotencyKey = buildIdempotencyKey(request.ticketId(), request.description());
        TriageResult existing = byIdempotencyKey.get(idempotencyKey);
        if (existing != null) {
            duplicateRequests.incrementAndGet();
            return existing;
        }

        AgentState state = new AgentState();
        state.setChatModelName(ollamaChatModel);
        state.setCanalOrigen(request.channel());
        String ticketText = mergeSubjectAndDescription(request.subject(), request.description());
        state.setTicketOriginal(ticketText);
        state.addMessage(new AgentMessage("usuario", "Ticket recibido desde " + request.channel() + ": " + ticketText));

        executeWorkflow(state, ticketText);

        totalProcessed.incrementAndGet();
        TriageStatus status = determineStatus(state);
        String reviewReason = buildReviewReason(state, status);
        if (status == TriageStatus.AUTO_ROUTED) {
            autoRouted.incrementAndGet();
        } else {
            pendingReview.incrementAndGet();
        }

        String triageId = UUID.randomUUID().toString();
        TriageResult result = TriageResult.fromState(triageId, request.ticketId(), idempotencyKey, status, reviewReason, state);
        byId.put(triageId, result);
        byIdempotencyKey.put(idempotencyKey, result);
        if (status == TriageStatus.PENDING_REVIEW) {
            pendingReviewQueue.add(result);
        }
        triageReportWriter.write(result);
        return result;
    }

    public Optional<TriageResult> getById(String triageId) {
        return Optional.ofNullable(byId.get(triageId));
    }

    public List<TriageResult> getPendingReview() {
        return new ArrayList<>(pendingReviewQueue);
    }

    public void markAsReviewed(String triageId) {
        TriageResult result = byId.get(triageId);
        if (result == null || result.status() != TriageStatus.PENDING_REVIEW) {
            return;
        }
        humanReviewed.incrementAndGet();
        pendingReviewQueue.removeIf(item -> item.triageId().equals(triageId));
    }

    public TriageMetricsSnapshot getMetrics() {
        long total = totalProcessed.get();
        long auto = autoRouted.get();
        long pending = pendingReview.get();
        long reviewed = humanReviewed.get();
        double autoRate = total == 0 ? 0.0 : (double) auto / total;
        double reworkRate = total == 0 ? 0.0 : (double) reviewed / total;
        double falseRoutingRate = auto == 0 ? 0.0 : (double) reviewed / auto;
        return new TriageMetricsSnapshot(
                total,
                auto,
                pending,
                duplicateRequests.get(),
                reviewed,
                autoRate,
                reworkRate,
                falseRoutingRate
        );
    }

    private void executeWorkflow(AgentState state, String ticketPayload) {
        List<String> phases = workflowProperties.getPhases();
        int recursionLimit = workflowProperties.getRecursionLimit();

        for (int i = 0; i < recursionLimit; i++) {
            String next = managerAgent.decideNext(state, phases);
            state.setNext(next);
            if ("FINISH".equals(next)) {
                break;
            }
            AgentMessage message = executeWithRetry(next, state, ticketPayload);
            state.addMessage(message);
        }
    }

    private AgentMessage executeWithRetry(String phase, AgentState state, String ticketPayload) {
        int maxRetries = workflowProperties.getMaxRetriesPerAgent();
        long backoff = Math.max(0L, workflowProperties.getRetryInitialBackoffMs());
        int multiplier = Math.max(1, workflowProperties.getRetryBackoffMultiplier());

        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            long startNanos = System.nanoTime();
            try {
                AgentMessage message = executeAgent(phase, state, ticketPayload);
                long elapsed = Duration.ofNanos(System.nanoTime() - startNanos).toMillis();
                state.getDurationMsByPhase().put(phase, elapsed);
                return message;
            } catch (RuntimeException ex) {
                state.registerFailure(phase, ex.getMessage());
                if (attempt >= maxRetries) {
                    long elapsed = Duration.ofNanos(System.nanoTime() - startNanos).toMillis();
                    state.getDurationMsByPhase().put(phase, elapsed);
                    String degraded = "Fase degradada por error: " + state.getLastError(phase);
                    state.getRawOutputByPhase().put(phase, degraded);
                    return new AgentMessage(phase, degraded);
                }
                safeSleep(backoff);
                backoff = backoff * multiplier;
            }
        }

        String degraded = "Fase degradada por error no controlado";
        state.getRawOutputByPhase().put(phase, degraded);
        return new AgentMessage(phase, degraded);
    }

    private AgentMessage executeAgent(String phase, AgentState state, String ticketPayload) {
        return switch (phase) {
            case "normalizador_ticket" -> structureMapperAgent.execute(state, ticketPayload);
            case "clasificador_ticket" -> entryPointsAnalystAgent.execute(state, ticketPayload);
            case "priorizador_enrutador_ticket" -> welcomeGuideWriterAgent.execute(state, ticketPayload);
            default -> throw new IllegalArgumentException("Agente no soportado: " + phase);
        };
    }

    private TriageStatus determineStatus(AgentState state) {
        boolean lowConfidence = state.getConfidenceByPhase().values().stream()
                .anyMatch(value -> value < workflowProperties.getConfidenceThreshold());
        boolean missingCoreFields = isBlank(state.getDominioTecnico())
                || isBlank(state.getPrioridadOperativa())
                || isBlank(state.getEquipoDestino());
        return (lowConfidence || missingCoreFields) ? TriageStatus.PENDING_REVIEW : TriageStatus.AUTO_ROUTED;
    }

    private String buildReviewReason(AgentState state, TriageStatus status) {
        if (status == TriageStatus.AUTO_ROUTED) {
            return "";
        }
        boolean lowConfidence = state.getConfidenceByPhase().values().stream()
                .anyMatch(value -> value < workflowProperties.getConfidenceThreshold());
        boolean missingCoreFields = isBlank(state.getDominioTecnico())
                || isBlank(state.getPrioridadOperativa())
                || isBlank(state.getEquipoDestino());
        if (lowConfidence && missingCoreFields) {
            return "Baja confianza y datos incompletos para enrutado.";
        }
        if (lowConfidence) {
            return "Baja confianza en una o mas fases del flujo.";
        }
        return "Datos incompletos para enrutado automatico.";
    }

    private String mergeSubjectAndDescription(String subject, String description) {
        if (subject == null || subject.isBlank()) {
            return description;
        }
        return "Asunto: " + subject.trim() + "\nDescripcion: " + description;
    }

    private String buildIdempotencyKey(String ticketId, String description) {
        String payload = ticketId + "|" + description;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return ticketId + ":" + HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("No se puede calcular hash de idempotencia", ex);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private void safeSleep(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
