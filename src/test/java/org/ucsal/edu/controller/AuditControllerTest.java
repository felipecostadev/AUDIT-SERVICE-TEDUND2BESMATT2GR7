package org.ucsal.edu.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.ucsal.edu.dto.AuditEventResponse;
import org.ucsal.edu.service.AuditService;

@WebMvcTest(AuditController.class)
class AuditControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AuditService service;

    @Test
    void registersEvent() throws Exception {
        var saved = new AuditEventResponse(1L, "request-service", 7L, "admin@campus.local", "CRIAR", "requests",
                "55", "", 201, OffsetDateTime.parse("2026-11-30T10:00:00-03:00"),
                OffsetDateTime.parse("2026-11-30T10:00:01-03:00"));
        when(service.register(any())).thenReturn(saved);

        mvc.perform(post("/api/audit/events").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"source_service\":\"request-service\",\"action\":\"CRIAR\",\"entity\":\"requests\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.source_service").value("request-service"));
    }

    @Test
    void rejectsEventWithoutAction() throws Exception {
        mvc.perform(post("/api/audit/events").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"source_service\":\"request-service\",\"entity\":\"requests\"}"))
                .andExpect(status().isBadRequest());
    }
}
