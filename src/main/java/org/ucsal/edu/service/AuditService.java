package org.ucsal.edu.service;

import java.time.OffsetDateTime;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.ucsal.edu.dto.AuditEventRequest;
import org.ucsal.edu.dto.AuditEventResponse;
import org.ucsal.edu.dto.AuditPage;
import org.ucsal.edu.dto.AuditQuery;
import org.ucsal.edu.repository.AuditEventRepository;

@Service
public class AuditService {

    private final AuditEventRepository repository;

    public AuditService(AuditEventRepository repository) {
        this.repository = repository;
    }

    public AuditEventResponse register(AuditEventRequest r) {
        String email = blankToNull(r.actorEmail());
        if (email != null) email = email.toLowerCase(Locale.ROOT);
        var event = new AuditEventRequest(
                r.sourceService().trim(),
                r.actorId(),
                email,
                r.action().trim(),
                r.entity().trim(),
                blankToNull(r.entityId()),
                r.detail() == null ? "" : r.detail(),
                r.result(),
                r.occurredAt() == null ? OffsetDateTime.now() : r.occurredAt());
        return repository.insert(event);
    }

    public AuditEventResponse get(long id) {
        return repository.find(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado."));
    }

    public AuditPage search(AuditQuery q) {
        if (q.page() < 0 || q.page() > 100000 || q.size() < 1 || q.size() > 100
                || (q.search() != null && q.search().length() > 180)
                || (q.from() != null && q.to() != null && q.from().isAfter(q.to())))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Filtro inválido.");
        return new AuditPage(repository.search(q), q.page(), q.size(), repository.count(q));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

}