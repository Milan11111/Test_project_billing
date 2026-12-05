package com.restaurant.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.service.BranchContext;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Writes successful annotated mutations to the branch audit log. */
@Aspect
@Component
public class AuditAspect {
    private final JdbcTemplate jdbc;
    private final BranchContext branchContext;
    private final ObjectMapper mapper;

    /** Creates the audit aspect with JDBC, authenticated context and JSON support. */
    public AuditAspect(JdbcTemplate jdbc, BranchContext branchContext, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.branchContext = branchContext;
        this.mapper = mapper;
    }

    /** Persists actor, branch, action, result snapshot and request IP after success. */
    @AfterReturning(pointcut = "@annotation(com.restaurant.audit.Audited)", returning = "result")
    public void record(JoinPoint point, Object result) {
        try {
            long branchId = branchContext.branchId();
            long userId = branchContext.userId();
            Long businessId = jdbc.queryForObject("SELECT business_id FROM branches WHERE id=?", Long.class, branchId);
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
            String json = mapper.writeValueAsString(result == null ? java.util.Map.of() : result);
            jdbc.update("INSERT INTO audit_logs(business_id,branch_id,actor_user_id,action,entity_type,after_json,ip_address) VALUES(?,?,?,?,?,CAST(? AS JSON),?)",
                businessId, branchId, userId, point.getSignature().getName(), point.getTarget().getClass().getSimpleName(), json, request.getRemoteAddr());
        } catch (Exception ignored) {
            // Audit persistence failure must not hide the outcome of the business operation.
        }
    }
}
