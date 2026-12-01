package org.ucsal.edu.dto;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record AuditEventResponse(Long id, String sourceService, Long actorId, String actorEmail, String action, String entity, String entityId, String detail, Integer result, OffsetDateTime occurredAt, OffsetDateTime createdAt) {

}