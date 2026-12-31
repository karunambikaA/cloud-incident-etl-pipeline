# Cloud Incident & Log Analytics ETL Pipeline

An end-to-end automated log ingestion, validation, and incident alerting pipeline built with **Java, SQL, and Python**. Designed to simulate enterprise production monitoring, detect SLA latency breaches, and generate structured analytics for root-cause investigation.

## Architecture & Workflow
1. **Log Generation (`generate_logs.py`):** Simulates multi-service cloud application logs (`INFO`, `WARN`, `ERROR`, `CRITICAL`) with response latency metrics.
2. **ETL & Alert Engine (`LogETLPipeline.java`):** Parses raw log streams, validates schema integrity, flags SLA breaches (`>1000ms` latency or `CRITICAL` events), tracks service error frequencies via `HashMap`, and batch-loads clean records into a relational SQL database (`JDBC`).
3. **Incident Analytics (`analytics_queries.sql`):** Runs SQL aggregations, `CASE` metrics, and `RANK()` window functions to identify high-risk microservices and latency spikes.

## Tech Stack
- **Core ETL & Data Structures:** Java (JDBC, `HashMap`, `BufferedReader`, Batch Processing)
- **Database & Analytics:** SQL (SQLite / MySQL, Window Functions, Aggregations)
- **Log Simulation & Scripting:** Python
