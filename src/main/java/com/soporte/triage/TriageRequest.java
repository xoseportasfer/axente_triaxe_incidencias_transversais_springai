package com.soporte.triage;

import jakarta.validation.constraints.NotBlank;

public record TriageRequest(
        @NotBlank String ticketId,
        @NotBlank String channel,
        String subject,
        @NotBlank String description
) {
}
