package com.soporte.triage;

import com.soporte.triage.config.WorkflowProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.OffsetDateTime;
import java.util.Map;

@Component
public class TriageReportWriter {

    private static final Logger log = LoggerFactory.getLogger(TriageReportWriter.class);

    private final WorkflowProperties workflowProperties;

    public TriageReportWriter(WorkflowProperties workflowProperties) {
        this.workflowProperties = workflowProperties;
    }

    public void write(TriageResult result) {
        Path outputPath = Path.of(workflowProperties.getOutputFile());
        try {
            boolean firstEntry = !Files.exists(outputPath) || Files.size(outputPath) == 0;
            StringBuilder out = new StringBuilder();
            if (firstEntry) {
                out.append("# Log de triajes de incidencias transversales\n\n");
                out.append("_Cada seccion es un triaje; las mas recientes se anaden al final._\n\n");
            } else {
                out.append("\n\n---\n\n");
            }
            out.append(buildTriageSection(result));

            Files.writeString(
                    outputPath,
                    out.toString(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
            log.debug("Triaje anadido al informe {}", outputPath.toAbsolutePath());
        } catch (IOException ex) {
            log.warn("No se pudo guardar el informe en {}: {}", outputPath.toAbsolutePath(), ex.getMessage());
        }
    }

    private StringBuilder buildTriageSection(TriageResult result) {
        StringBuilder report = new StringBuilder();
        report.append("## Triaje `").append(result.ticketId()).append("` — `").append(result.triageId()).append("`\n\n");
        report.append("- Fecha: ").append(OffsetDateTime.now()).append("\n");
        report.append("- triageId: ").append(result.triageId()).append("\n");
        report.append("- ticketId: ").append(result.ticketId()).append("\n");
        report.append("- idempotencia: ").append(result.idempotencyKey()).append("\n");
        report.append("- Canal origen: ").append(valueOrDefault(result.canalOrigen())).append("\n");
        report.append("- Estado: ").append(result.status()).append("\n");
        report.append("- Motivo revision: ").append(valueOrDefault(result.reviewReason())).append("\n\n");
        report.append("### Estado estructurado\n\n");
        report.append("- ticketOriginal: ").append(valueOrDefault(result.ticketOriginal())).append("\n");
        report.append("- ticketNormalizado: ").append(valueOrDefault(result.ticketNormalizado())).append("\n");
        report.append("- dominioTecnico: ").append(valueOrDefault(result.dominioTecnico())).append("\n");
        report.append("- urgencia: ").append(valueOrDefault(result.urgencia())).append("\n");
        report.append("- impacto: ").append(valueOrDefault(result.impacto())).append("\n");
        report.append("- tipoProblema: ").append(valueOrDefault(result.tipoProblema())).append("\n");
        report.append("- prioridadOperativa: ").append(valueOrDefault(result.prioridadOperativa())).append("\n");
        report.append("- equipoDestino: ").append(valueOrDefault(result.equipoDestino())).append("\n");
        report.append("- sintomasClave: ").append(result.sintomasClave().isEmpty() ? "no disponible" : String.join("; ", result.sintomasClave())).append("\n");
        report.append("- equiposSugeridos: ").append(result.equiposSugeridos().isEmpty() ? "no disponible" : String.join("; ", result.equiposSugeridos())).append("\n");
        report.append("- contextoTecnicoMinimo: ").append(valueOrDefault(result.contextoTecnicoMinimo())).append("\n\n");
        report.append("### Observabilidad\n\n");
        report.append("- confidenceByPhase: ").append(result.confidenceByPhase()).append("\n");
        report.append("- durationMsByPhase: ").append(result.durationMsByPhase()).append("\n\n");
        report.append("### Trazabilidad\n\n");
        report.append("- modelo_chat: ").append(valueOrDefault(result.chatModelName())).append("\n");
        if (result.rawOutputByPhase() == null || result.rawOutputByPhase().isEmpty()) {
            report.append("- salida_bruta_por_fase: (sin datos)\n");
        } else {
            report.append("- salida_bruta_por_fase:\n\n");
            for (Map.Entry<String, String> e : result.rawOutputByPhase().entrySet()) {
                report.append("#### Fase: `").append(e.getKey()).append("`\n\n");
                report.append("```text\n");
                report.append(e.getValue() == null ? "" : e.getValue());
                report.append("\n```\n\n");
            }
        }
        return report;
    }

    private String valueOrDefault(String value) {
        return value == null || value.isBlank() ? "no disponible" : value;
    }
}
