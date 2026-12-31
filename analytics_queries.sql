-- 1. Service Reliability & SLA Breach Summary
SELECT 
    service_name,
    COUNT(*) AS total_requests,
    SUM(CASE WHEN log_level IN ('ERROR', 'CRITICAL') THEN 1 ELSE 0 END) AS failed_requests,
    ROUND(AVG(latency_ms), 2) AS avg_latency_ms,
    SUM(sla_breach) AS total_sla_breaches
FROM service_logs
GROUP BY service_name
HAVING total_sla_breaches > 0
ORDER BY total_sla_breaches DESC;

-- 2. Rank Services by Failure Rate (Window Function)
SELECT 
    service_name,
    COUNT(*) AS total_events,
    SUM(sla_breach) AS breach_count,
    RANK() OVER (ORDER BY SUM(sla_breach) DESC) AS incident_severity_rank
FROM service_logs
GROUP BY service_name;

-- 3. Detect High-Latency Spikes (> 1500ms) for Root-Cause Analysis
SELECT 
    log_timestamp,
    service_name,
    log_level,
    latency_ms
FROM service_logs
WHERE latency_ms > 1500
ORDER BY latency_ms DESC
LIMIT 10;
