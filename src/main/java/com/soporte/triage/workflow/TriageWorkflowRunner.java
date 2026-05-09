package com.soporte.triage.workflow;

import com.soporte.triage.TriageProcessingService;
import com.soporte.triage.TriageRequest;
import com.soporte.triage.config.WorkflowProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "triage.workflow", name = "cli-enabled", havingValue = "true")
public class TriageWorkflowRunner implements CommandLineRunner {

    private final WorkflowProperties workflowProperties;
    private final TriageProcessingService triageProcessingService;

    public TriageWorkflowRunner(WorkflowProperties workflowProperties,
                                TriageProcessingService triageProcessingService) {
        this.workflowProperties = workflowProperties;
        this.triageProcessingService = triageProcessingService;
    }

    @Override
    public void run(String... args) {
        String ticketChannel = workflowProperties.getDefaultTicketChannel();
        String ticketPayload = workflowProperties.getDefaultTicketPayload();
        if (args.length > 1) {
            ticketChannel = args[0];
            ticketPayload = args[1];
        } else if (args.length == 1) {
            String[] parts = args[0].split("\\|", 2);
            if (parts.length == 2) {
                ticketChannel = parts[0].trim();
                ticketPayload = parts[1].trim();
            } else {
                ticketPayload = args[0];
            }
        }
        System.out.println("--- AGENTE DE TRIAGE DE INCIDENCIAS TRANSVERSALES ---");
        TriageRequest request = new TriageRequest(
                "cli-" + System.currentTimeMillis(),
                ticketChannel,
                "Ticket CLI",
                ticketPayload
        );
        triageProcessingService.process(request);
        System.out.println("\n[OUTPUT]: resultados guardados en "
                + java.nio.file.Path.of(workflowProperties.getOutputFile()).toAbsolutePath());
    }
}
