package org.ucsal.edu.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.server.ResponseStatusException;
import org.ucsal.edu.dto.AuditEventRequest;
import org.ucsal.edu.dto.AuditQuery;
import org.ucsal.edu.repository.AuditEventRepository;

class AuditServiceTest {

    private final AuditEventRepository repository = mock(AuditEventRepository.class);
    private final AuditService service = new AuditService(repository);

    @Test
    void normalizesEventBeforeSaving() {
        service.register(new AuditEventRequest(" request-service ", 7L, "ADMIN@Campus.Local", " CRIAR ",
                " requests ", " ", null, 201, null));

        var captor = ArgumentCaptor.forClass(AuditEventRequest.class);
        verify(repository).insert(captor.capture());
        var saved = captor.getValue();

        assertEquals("request-service", saved.sourceService());
        assertEquals("admin@campus.local", saved.actorEmail());
        assertEquals("CRIAR", saved.action());
        assertEquals("requests", saved.entity());
        assertNull(saved.entityId());
        assertEquals("", saved.detail());
        assertNotNull(saved.occurredAt());
    }

    @Test
    void rejectsInvalidPageSize() {
        var query = new AuditQuery(null, null, null, null, null, null, null, null, 0, 500);
        assertThrows(ResponseStatusException.class, () -> service.search(query));
    }
}
