import random
from datetime import datetime, timedelta

SERVICES = ["auth-service", "payment-api", "order-engine", "inventory-db"]
LEVELS = ["INFO", "INFO", "INFO", "WARN", "ERROR", "CRITICAL"]

def create_sample_logs(filename="server_logs.txt", total_lines=200):
    start_time = datetime.now() - timedelta(hours=2)
    with open(filename, "w") as file:
        for i in range(total_lines):
            timestamp = (start_time + timedelta(seconds=i * 30)).strftime("%Y-%m-%d %H:%M:%S")
            service = random.choice(SERVICES)
            level = random.choice(LEVELS)
            latency_ms = random.randint(40, 2500) if level in ["ERROR", "CRITICAL"] else random.randint(20, 300)
            file.write(f"{timestamp} | {service} | {level} | latency={latency_ms}ms\n")
    print(f"Generated {total_lines} log records in {filename}")

if __name__ == "__main__":
    create_sample_logs()
