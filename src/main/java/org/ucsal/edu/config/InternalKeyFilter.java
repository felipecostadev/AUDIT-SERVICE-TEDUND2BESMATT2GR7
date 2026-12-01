package org.ucsal.edu.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class InternalKeyFilter extends OncePerRequestFilter {

    private final String key;

    public InternalKeyFilter(@Value("${audit.internal-key:}") String key) {
        this.key = key;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        return key.isBlank() || !(req.getMethod().equals("POST") && req.getRequestURI().startsWith("/api/audit/"));
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req, @NonNull HttpServletResponse res, @NonNull FilterChain chain) throws ServletException, IOException {

        final var received = req.getHeader("X-Internal-Service-Key");

        final var ok = received != null && MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8), received.getBytes(StandardCharsets.UTF_8));

        if (!ok) {
            res.setStatus(401);
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("{\"message\":\"Chave de serviço interna ausente ou inválida.\"}");
            return;
        }

        chain.doFilter(req, res);

    }

}