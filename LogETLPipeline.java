import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class LogETLPipeline {

    private static final String DB_URL = "jdbc:sqlite:incident_logs.db";
    private static final int LATENCY_THRESHOLD_MS = 1000;

    public static void main(String[] args) {
        String logFile = "server_logs.txt";
        Map<String, Integer> errorCountByService = new HashMap<>();

        try (Connection conn = DriverManager.getConnection(DB_URL);
             BufferedReader reader = new BufferedReader(new FileReader(logFile))) {

            initializeDatabase(conn);

            String insertSQL = "INSERT INTO service_logs (log_timestamp, service_name, log_level, latency_ms, sla_breach) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(insertSQL);

            String line;
            int processedCount = 0;

            while ((line = reader.readLine()) != null) {
                // Parse format: timestamp | service | level | latency=120ms
                String[] parts = line.split("\\|");
                if (parts.length != 4) continue; // Skip malformed records

                String timestamp = parts[0].trim();
                String service = parts[1].trim();
                String level = parts[2].trim();
                int latency = Integer.parseInt(parts[3].replace("latency=", "").replace("ms", "").trim());

                boolean isSlaBreach = latency > LATENCY_THRESHOLD_MS || level.equals("CRITICAL");

                // Load clean record into SQL database
                pstmt.setString(1, timestamp);
                pstmt.setString(2, service);
                pstmt.setString(3, level);
                pstmt.setInt(4, latency);
                pstmt.setInt(5, isSlaBreach ? 1 : 0);
                pstmt.addBatch();

                // Track error counts per service using HashMap
                if (level.equals("ERROR") || level.equals("CRITICAL")) {
                    errorCountByService.put(service, errorCountByService.getOrDefault(service, 0) + 1);
                }
                processedCount++;
            }

            pstmt.executeBatch();
            System.out.println("ETL Complete. Loaded " + processedCount + " validated records into SQL.");
            triggerAlerts(errorCountByService);

        } catch (Exception e) {
            System.err.println("Pipeline failed: " + e.getMessage());
        }
    }

    private static void initializeDatabase(Connection conn) throws Exception {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS service_logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                log_timestamp TEXT NOT NULL,
                service_name TEXT NOT NULL,
                log_level TEXT NOT NULL,
                latency_ms INTEGER NOT NULL,
                sla_breach INTEGER NOT NULL
            );
            """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
        }
    }

    private static void triggerAlerts(Map<String, Integer> errorCounts) {
        System.out.println("\n--- AUTOMATED INCIDENT ALERTS ---");
        for (Map.Entry<String, Integer> entry : errorCounts.entrySet()) {
            if (entry.getValue() >= 5) {
                System.out.println("[ALERT] High error rate on " + entry.getKey() + ": " + entry.getValue() + " failures detected.");
            }
        }
    }
}
