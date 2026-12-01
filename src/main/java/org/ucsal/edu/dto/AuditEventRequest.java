package org.ucsal.edu.dto;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record AuditEventRequest(@NotBlank(message = "é obrigatório") @Size(max = 80, message = "deve ter no máximo 80 caracteres") String sourceService, Long actorId, @Size(max = 180, message = "deve ter no máximo 180 caracteres") String actorEmail, @NotBlank(message = "é obrigatório") @Size(max = 80, message = "deve ter no máximo 80 caracteres") String action, @NotBlank(message = "é obrigatório") @Size(max = 255, message = "deve ter no máximo 255 caracteres") String entity, @Size(max = 80, message = "deve ter no máximo 80 caracteres") String entityId, @Size(max = 4000, message = "deve ter no máximo 4000 caracteres") String detail, Integer result, OffsetDateTime occurredAt) {

}