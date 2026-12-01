package org.ucsal.edu.repository;

import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.ucsal.edu.dto.AuditEventRequest;
import org.ucsal.edu.dto.AuditEventResponse;
import org.ucsal.edu.dto.AuditQuery;

@Repository
public class AuditEventRepository {

    private static final String COLUMNS =
            "id, source_service, actor_id, actor_email, action, entity, entity_id, detail, result, occurred_at, created_at";

    private static final RowMapper<AuditEventResponse> MAPPER = (rs, i) -> new AuditEventResponse(
            rs.getLong("id"),
            rs.getString("source_service"),
            rs.getObject("actor_id", Long.class),
            rs.getString("actor_email"),
            rs.getString("action"),
            rs.getString("entity"),
            rs.getString("entity_id"),
            rs.getString("detail"),
            rs.getObject("result", Integer.class),
            rs.getObject("occurred_at", OffsetDateTime.class),
            rs.getObject("created_at", OffsetDateTime.class));

    private final NamedParameterJdbcTemplate jdbc;

    public AuditEventRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public AuditEventResponse insert(AuditEventRequest e) {
        var p = new MapSqlParameterSource()
                .addValue("source", e.sourceService())
                .addValue("actorId", e.actorId(), Types.BIGINT)
                .addValue("email", e.actorEmail(), Types.VARCHAR)
                .addValue("action", e.action())
                .addValue("entity", e.entity())
                .addValue("entityId", e.entityId(), Types.VARCHAR)
                .addValue("detail", e.detail())
                .addValue("result", e.result(), Types.INTEGER)
                .addValue("occurredAt", e.occurredAt());
        return jdbc.queryForObject(
                "INSERT INTO audit_log(source_service,actor_id,actor_email,action,entity,entity_id,detail,result,occurred_at) "
                        + "VALUES (:source,:actorId,:email,:action,:entity,:entityId,:detail,:result,:occurredAt) RETURNING " + COLUMNS,
                p, MAPPER);
    }

    public Optional<AuditEventResponse> find(long id) {
        var rows = jdbc.query("SELECT " + COLUMNS + " FROM audit_log WHERE id=:id",
                new MapSqlParameterSource("id", id), MAPPER);
        return rows.stream().findFirst();
    }

    public List<AuditEventResponse> search(AuditQuery q) {
        var p = new MapSqlParameterSource();
        String where = where(q, p);
        p.addValue("limit", q.size());
        p.addValue("offset", (long) q.page() * q.size());
        return jdbc.query("SELECT " + COLUMNS + " FROM audit_log" + where
                + " ORDER BY occurred_at DESC, id DESC LIMIT :limit OFFSET :offset", p, MAPPER);
    }

    public long count(AuditQuery q) {
        var p = new MapSqlParameterSource();
        Long total = jdbc.queryForObject("SELECT count(*) FROM audit_log" + where(q, p), p, Long.class);
        return total == null ? 0 : total;
    }

    private static String where(AuditQuery q, MapSqlParameterSource p) {
        var sql = new StringBuilder(" WHERE 1=1");
        if (notBlank(q.search())) {
            sql.append(" AND (coalesce(actor_email,'') ILIKE :search OR entity ILIKE :search OR action ILIKE :search)");
            p.addValue("search", "%" + escapeLike(q.search().trim()) + "%");
        }
        if (notBlank(q.actor())) {
            sql.append(" AND actor_email = :actor");
            p.addValue("actor", q.actor().trim().toLowerCase());
        }
        if (notBlank(q.action())) {
            sql.append(" AND action = :action");
            p.addValue("action", q.action().trim());
        }
        if (notBlank(q.entity())) {
            sql.append(" AND entity = :entity");
            p.addValue("entity", q.entity().trim());
        }
        if (notBlank(q.entityId())) {
            sql.append(" AND entity_id = :entityId");
            p.addValue("entityId", q.entityId().trim());
        }
        if (notBlank(q.sourceService())) {
            sql.append(" AND source_service = :source");
            p.addValue("source", q.sourceService().trim());
        }
        if (q.from() != null) {
            sql.append(" AND occurred_at >= :from");
            p.addValue("from", q.from());
        }
        if (q.to() != null) {
            sql.append(" AND occurred_at <= :to");
            p.addValue("to", q.to());
        }
        return sql.toString();
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

}