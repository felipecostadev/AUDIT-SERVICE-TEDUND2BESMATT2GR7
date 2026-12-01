package org.ucsal.edu.controller;

import java.net.URI;
import java.time.OffsetDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.ucsal.edu.dto.AuditEventRequest;
import org.ucsal.edu.dto.AuditEventResponse;
import org.ucsal.edu.dto.AuditPage;
import org.ucsal.edu.dto.AuditQuery;
import org.ucsal.edu.service.AuditService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService service;

    public AuditController(AuditService service) {
        this.service = service;
    }

    @PostMapping("/events")
    public ResponseEntity<AuditEventResponse> register(@Valid @RequestBody AuditEventRequest body) {
        final var saved = service.register(body);
        return ResponseEntity.created(URI.create("/api/audit/events/" + saved.id())).body(saved);
    }

    @GetMapping("/events")
    public AuditPage list(@RequestParam(required = false) String search, @RequestParam(required = false) String actor, @RequestParam(required = false) String action, @RequestParam(required = false) String entity, @RequestParam(required = false) String entityId, @RequestParam(required = false) String sourceService, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "100") int size) {
        return service.search(new AuditQuery(search, actor, action, entity, entityId, sourceService, from, to, page, size));
    }

    @GetMapping("/events/{id}")
    public AuditEventResponse get(@PathVariable long id) {
        return service.get(id);
    }

}