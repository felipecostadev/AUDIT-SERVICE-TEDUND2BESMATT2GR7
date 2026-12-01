package org.ucsal.edu.dto;

import java.time.OffsetDateTime;

public record AuditQuery(String search, String actor, String action, String entity, String entityId, String sourceService, OffsetDateTime from, OffsetDateTime to, int page, int size) {

}